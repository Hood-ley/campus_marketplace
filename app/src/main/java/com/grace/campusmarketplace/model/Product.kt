package com.grace.campusmarketplace.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val category: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val averageRating: Double = 0.0,
    val ratingCount: Int = 0,
    val isService: Boolean = false,
    val schoolPickup: Boolean = true,
    val homeDelivery: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "name" to name,
            "description" to description,
            "price" to price,
            "imageUrl" to imageUrl,
            "category" to category,
            "sellerId" to sellerId,
            "sellerName" to sellerName,
            "averageRating" to averageRating,
            "ratingCount" to ratingCount,
            "isService" to isService,
            "schoolPickup" to schoolPickup,
            "homeDelivery" to homeDelivery,
            "timestamp" to timestamp
        )
    }
}
