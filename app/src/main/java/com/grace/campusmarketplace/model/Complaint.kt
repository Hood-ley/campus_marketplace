package com.grace.campusmarketplace.model

data class Complaint(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val targetId: String = "", // Product or Order ID
    val targetName: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // PENDING, RESOLVED
)
