package com.grace.campusmarketplace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.grace.campusmarketplace.model.Order
import com.grace.campusmarketplace.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class OrderState {
    object Idle : OrderState()
    object Loading : OrderState()
    data class Success(val message: String) : OrderState()
    data class Error(val message: String) : OrderState()
}

class OrderViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _orderState = MutableStateFlow<OrderState>(OrderState.Idle)
    val orderState: StateFlow<OrderState> = _orderState

    private val _myOrders = MutableStateFlow<List<Order>>(emptyList())
    val myOrders: StateFlow<List<Order>> = _myOrders

    private val _incomingOrders = MutableStateFlow<List<Order>>(emptyList())
    val incomingOrders: StateFlow<List<Order>> = _incomingOrders

    private val _allOrders = MutableStateFlow<List<Order>>(emptyList())
    val allOrders: StateFlow<List<Order>> = _allOrders

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications

    private var myOrdersListener: ListenerRegistration? = null
    private var incomingOrdersListener: ListenerRegistration? = null
    private var allOrdersListener: ListenerRegistration? = null
    private var notificationsListener: ListenerRegistration? = null

    fun placeOrder(order: Order) {
        viewModelScope.launch {
            _orderState.value = OrderState.Loading
            try {
                val orderId = db.collection("orders").document().id
                val finalOrder = order.copy(
                    id = orderId, 
                    timestamp = System.currentTimeMillis()
                )
                db.collection("orders").document(orderId).set(finalOrder).await()
                
                // OBJECTIVE: POST - Send alert to Seller and Admin
                postNotification(
                    userId = order.sellerId,
                    title = "New Order!",
                    message = "${order.buyerName} placed an order for ${order.productName}",
                    orderId = orderId
                )

                postNotification(
                    userId = "ADMIN",
                    title = "System: New Transaction",
                    message = "Order $orderId placed: ${order.buyerName} -> ${order.sellerName}",
                    orderId = orderId
                )

                _orderState.value = OrderState.Success("Order placed successfully!")
            } catch (e: Exception) {
                _orderState.value = OrderState.Error(e.message ?: "Failed to place order")
            }
        }
    }

    // OBJECTIVE: POST - Update delivery choice (Stage 5 in diagram)
    fun updateDeliveryMethod(order: Order, method: String, address: String) {
        viewModelScope.launch {
            try {
                db.collection("orders").document(order.id).update(
                    "deliveryMethod", method,
                    "deliveryAddress", address
                ).await()

                // Notify Seller and Admin
                postNotification(
                    userId = order.sellerId,
                    title = "Delivery Selected",
                    message = "${order.buyerName} selected $method for ${order.productName}",
                    orderId = order.id
                )
                postNotification(userId = "ADMIN", title = "System: Delivery Update", message = "Order ${order.id}: $method selected.", orderId = order.id)
            } catch (e: Exception) { /* handle error */ }
        }
    }

    fun updatePaymentStatus(orderId: String, status: String) {
        viewModelScope.launch {
            try {
                db.collection("orders").document(orderId).update("paymentStatus", status).await()
            } catch (e: Exception) { /* handle error */ }
        }
    }

    fun submitRating(order: Order, rating: Int, review: String) {
        viewModelScope.launch {
            try {
                // Update order rating
                db.collection("orders").document(order.id).update(
                    "rating", rating,
                    "review", review
                ).await()

                // Update product rating (atomically)
                db.runTransaction { transaction ->
                    val productRef = db.collection("products").document(order.productId)
                    val snapshot = transaction.get(productRef)
                    val currentAvg = snapshot.getDouble("averageRating") ?: 0.0
                    val currentCount = snapshot.getLong("ratingCount") ?: 0L
                    
                    val newCount = currentCount + 1
                    val newAvg = ((currentAvg * currentCount) + rating) / newCount
                    
                    transaction.update(productRef, "averageRating", newAvg)
                    transaction.update(productRef, "ratingCount", newCount)
                }.await()

                // Notify Seller about the review
                postNotification(
                    userId = order.sellerId,
                    title = "New Review! ⭐ $rating/5",
                    message = "${order.buyerName} left a review for ${order.productName}: \"$review\"",
                    orderId = order.id
                )

                _orderState.value = OrderState.Success("Thank you for your feedback!")
            } catch (e: Exception) {
                _orderState.value = OrderState.Error("Failed to submit rating")
            }
        }
    }

    fun updateOrderStatus(order: Order, newStatus: String) {
        viewModelScope.launch {
            try {
                db.collection("orders").document(order.id).update("status", newStatus).await()
                
                val title: String
                val message: String
                val recipientId: String

                when (newStatus) {
                    "ACCEPTED" -> {
                        title = "Order Accepted"
                        message = "Your order for ${order.productName} has been accepted by ${order.sellerName}."
                        recipientId = order.buyerId
                    }
                    "REJECTED" -> {
                        title = "Order Rejected"
                        message = "Sorry, your order for ${order.productName} was rejected."
                        recipientId = order.buyerId
                    }
                    "READY" -> {
                        title = "Ready for Pickup"
                        message = "Your order for ${order.productName} is ready! Location: ${order.deliveryAddress}"
                        recipientId = order.buyerId
                    }
                    "COMPLETED" -> {
                        title = "Order Completed"
                        message = "${order.buyerName} has confirmed receipt of ${order.productName}. Payment released."
                        recipientId = order.sellerId
                        
                        // Notify Admin of completed transaction
                        postNotification(
                            userId = "ADMIN",
                            title = "System: Transaction Completed",
                            message = "Order ${order.id} finished. Releasing Ksh ${order.price} to ${order.sellerName}.",
                            orderId = order.id
                        )
                    }
                    else -> return@launch
                }

                // OBJECTIVE: POST - Send the status update notification
                postNotification(recipientId, title, message, order.id)

            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun rejectOrderWithReason(order: Order, reason: String) {
        viewModelScope.launch {
            try {
                db.collection("orders").document(order.id).update(
                    "status", "REJECTED",
                    "rejectionReason", reason
                ).await()

                postNotification(
                    userId = order.buyerId,
                    title = "Order Rejected",
                    message = "Your order for ${order.productName} was rejected. Reason: $reason",
                    orderId = order.id
                )
            } catch (e: Exception) { /* handle error */ }
        }
    }

    // OBJECTIVE: POST - Low-level communication post
    private suspend fun postNotification(userId: String, title: String, message: String, orderId: String) {
        val notifId = db.collection("notifications").document().id
        val notification = Notification(
            id = notifId,
            userId = userId,
            title = title,
            message = message,
            orderId = orderId
        )
        db.collection("notifications").document(notifId).set(notification).await()
    }

    // OBJECTIVE: READ - Observe order updates for Buyer/Seller
    fun listenToMyOrders(userId: String) {
        myOrdersListener?.remove()
        myOrdersListener = db.collection("orders")
            .whereEqualTo("buyerId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (snapshot != null) {
                    _myOrders.value = snapshot.toObjects(Order::class.java)
                }
            }
    }

    fun listenToIncomingOrders(sellerId: String) {
        incomingOrdersListener?.remove()
        incomingOrdersListener = db.collection("orders")
            .whereEqualTo("sellerId", sellerId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (snapshot != null) {
                    _incomingOrders.value = snapshot.toObjects(Order::class.java)
                }
            }
    }

    fun listenToAllOrders() {
        allOrdersListener?.remove()
        allOrdersListener = db.collection("orders")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (snapshot != null) {
                    _allOrders.value = snapshot.toObjects(Order::class.java)
                }
            }
    }

    fun listenToNotifications(userId: String) {
        notificationsListener?.remove()
        notificationsListener = db.collection("notifications")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (snapshot != null) {
                    _notifications.value = snapshot.toObjects(Notification::class.java)
                }
            }
    }

    fun markNotificationRead(notifId: String) {
        db.collection("notifications").document(notifId).update("isRead", true)
    }

    fun resetState() {
        _orderState.value = OrderState.Idle
    }

    fun clearListeners() {
        myOrdersListener?.remove()
        incomingOrdersListener?.remove()
        allOrdersListener?.remove()
        notificationsListener?.remove()
        _notifications.value = emptyList()
        _myOrders.value = emptyList()
        _incomingOrders.value = emptyList()
        _allOrders.value = emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        myOrdersListener?.remove()
        incomingOrdersListener?.remove()
        allOrdersListener?.remove()
        notificationsListener?.remove()
    }
}
