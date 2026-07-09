package com.grace.campusmarketplace.model

data class Conversation(
    val conversationId: String = "",
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = 0L,
    val participants: List<String> = emptyList()
)
