package com.grace.campusmarketplace.model

data class Notification(
    val id: String = "",
    val userId: String = "", // The person receiving the notification
    val title: String = "",
    val message: String = "",
    val orderId: String = "",
    val type: String = "ORDER_UPDATE", // ORDER_UPDATE, SYSTEM, MESSAGE
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
