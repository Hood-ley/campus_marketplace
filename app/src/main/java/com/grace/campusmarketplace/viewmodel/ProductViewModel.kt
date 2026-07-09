package com.grace.campusmarketplace.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.grace.campusmarketplace.model.Product
import com.grace.campusmarketplace.utils.CloudinaryUploader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ProductState {
    object Idle : ProductState()
    object Loading : ProductState()
    data class Success(val products: List<Product>) : ProductState()
    data class ProductLoaded(val product: Product) : ProductState()
    data class Error(val message: String) : ProductState()
    object UploadSuccess : ProductState()
}

class ProductViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _productState = MutableStateFlow<ProductState>(ProductState.Idle)
    val productState: StateFlow<ProductState> = _productState

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private var productsListener: ListenerRegistration? = null

    init {
        startListeningForProducts()
    }

    private fun startListeningForProducts() {
        productsListener?.remove()
        productsListener = db.collection("products")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _productState.value = ProductState.Error(e.message ?: "Failed to listen for products")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val productList = snapshot.toObjects(Product::class.java)
                    _products.value = productList
                    if (_productState.value !is ProductState.Loading && _productState.value !is ProductState.UploadSuccess) {
                        _productState.value = ProductState.Success(productList)
                    }
                }
            }
    }

    fun fetchProductById(productId: String) {
        viewModelScope.launch {
            _productState.value = ProductState.Loading
            try {
                val doc = db.collection("products").document(productId).get().await()
                val product = doc.toObject(Product::class.java)
                if (product != null) {
                    _productState.value = ProductState.ProductLoaded(product)
                } else {
                    _productState.value = ProductState.Error("Product not found")
                }
            } catch (e: Exception) {
                _productState.value = ProductState.Error(e.message ?: "Error loading product")
            }
        }
    }

    fun uploadProduct(
        context: Context,
        name: String,
        description: String,
        price: Double,
        category: String,
        imageUri: Uri?,
        sellerId: String,
        sellerName: String,
        isService: Boolean = false,
        schoolPickup: Boolean = true,
        homeDelivery: Boolean = false
    ) {
        viewModelScope.launch {
            _productState.value = ProductState.Loading
            try {
                var imageUrl = ""
                if (imageUri != null) {
                    // Using Cloudinary instead of Firebase Storage
                    imageUrl = CloudinaryUploader.uploadImage(context, imageUri)
                }

                val productId = db.collection("products").document().id
                val product = Product(
                    id = productId,
                    name = name,
                    description = description,
                    price = price,
                    imageUrl = imageUrl,
                    category = category,
                    sellerId = sellerId,
                    sellerName = sellerName,
                    isService = isService,
                    schoolPickup = schoolPickup,
                    homeDelivery = homeDelivery,
                    timestamp = System.currentTimeMillis()
                )

                db.collection("products").document(productId).set(product).await()
                _productState.value = ProductState.UploadSuccess
            } catch (e: Exception) {
                _productState.value = ProductState.Error(e.message ?: "Upload failed")
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            try {
                db.collection("products").document(productId).delete().await()
            } catch (e: Exception) {
                _productState.value = ProductState.Error(e.message ?: "Delete failed")
            }
        }
    }

    fun updateProduct(
        context: Context,
        productId: String,
        name: String,
        description: String,
        price: Double,
        category: String,
        imageUri: Uri?,
        existingImageUrl: String,
        isService: Boolean = false
    ) {
        viewModelScope.launch {
            _productState.value = ProductState.Loading
            try {
                var imageUrl = existingImageUrl
                if (imageUri != null) {
                    imageUrl = CloudinaryUploader.uploadImage(context, imageUri)
                }

                val updates = mapOf(
                    "name" to name,
                    "description" to description,
                    "price" to price,
                    "category" to category,
                    "imageUrl" to imageUrl,
                    "isService" to isService
                )

                db.collection("products").document(productId).update(updates).await()
                _productState.value = ProductState.UploadSuccess
            } catch (e: Exception) {
                _productState.value = ProductState.Error(e.message ?: "Update failed")
            }
        }
    }

    fun resetState() {
        _productState.value = ProductState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        productsListener?.remove()
    }
}
