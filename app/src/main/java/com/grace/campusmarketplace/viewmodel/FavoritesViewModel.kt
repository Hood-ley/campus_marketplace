package com.grace.campusmarketplace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.grace.campusmarketplace.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FavoritesViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private val _favoriteProductIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteProductIds: StateFlow<Set<String>> = _favoriteProductIds
    
    private val _favoriteProducts = MutableStateFlow<List<Product>>(emptyList())
    val favoriteProducts: StateFlow<List<Product>> = _favoriteProducts

    init {
        fetchFavorites()
    }

    fun fetchFavorites() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val snapshot = db.collection("users").document(userId).collection("favorites").get().await()
                val ids = snapshot.documents.map { it.id }.toSet()
                _favoriteProductIds.value = ids
                
                if (ids.isNotEmpty()) {
                    val productsSnapshot = db.collection("products")
                        .whereIn("id", ids.toList())
                        .get().await()
                    _favoriteProducts.value = productsSnapshot.toObjects(Product::class.java)
                } else {
                    _favoriteProducts.value = emptyList()
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun toggleFavorite(product: Product) {
        val userId = auth.currentUser?.uid ?: return
        val isFavorite = _favoriteProductIds.value.contains(product.id)
        
        viewModelScope.launch {
            try {
                if (isFavorite) {
                    db.collection("users").document(userId).collection("favorites").document(product.id).delete().await()
                    _favoriteProductIds.value = _favoriteProductIds.value - product.id
                    _favoriteProducts.value = _favoriteProducts.value.filter { it.id != product.id }
                } else {
                    db.collection("users").document(userId).collection("favorites").document(product.id).set(mapOf("timestamp" to System.currentTimeMillis())).await()
                    _favoriteProductIds.value = _favoriteProductIds.value + product.id
                    _favoriteProducts.value = _favoriteProducts.value + product
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
