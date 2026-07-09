package com.grace.campusmarketplace.model

data class Order(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productImageUrl: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val price: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val deliveryMethod: String = "", // PICKUP, HOME_DELIVERY
    val deliveryAddress: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED, READY, COMPLETED, CANCELLED
    val paymentStatus: String = "UNPAID", // UNPAID, PAID_TO_ADMIN, PAID_TO_SELLER
    val rating: Int = 0, // 0 to 5
    val review: String = "",
    val rejectionReason: String = "",
    val isService: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
