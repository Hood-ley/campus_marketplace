package com.grace.campusmarketplace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.grace.campusmarketplace.model.ChatMessage
import com.grace.campusmarketplace.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages
    
    private var messageListener: ListenerRegistration? = null

    fun sendMessage(senderId: String, receiverId: String, text: String, senderName: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            try {
                val messageId = db.collection("chats").document().id
                val message = ChatMessage(
                    id = messageId,
                    senderId = senderId,
                    receiverId = receiverId,
                    message = text,
                    timestamp = System.currentTimeMillis()
                )
                
                // Add to a global 'chats' collection for simplicity in this MVP
                // In a production app, you'd likely use subcollections or a more complex schema
                db.collection("chats").document(messageId).set(message).await()
                
                // Send notification to receiver
                val notifId = db.collection("notifications").document().id
                val notification = Notification(
                    id = notifId,
                    userId = receiverId,
                    title = "New Message from $senderName",
                    message = text,
                    type = "MESSAGE"
                )
                db.collection("notifications").document(notifId).set(notification).await()
                
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun listenForMessages(currentUserId: String, otherUserId: String) {
        messageListener?.remove()
        
        // Listen for messages where (sender=me AND receiver=them) OR (sender=them AND receiver=me)
        // Note: Firestore doesn't support OR in a simple way for different fields without complex queries
        // For this demo, we'll fetch all messages involving both and filter locally, 
        // OR better, use a composite ID for a 'conversation'
        
        val participants = listOf(currentUserId, otherUserId).sorted()
        val conversationId = participants.joinToString("_")
        
        messageListener = db.collection("chats")
            .whereIn("senderId", listOf(currentUserId, otherUserId))
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (snapshot != null) {
                    val allMsgs = snapshot.toObjects(ChatMessage::class.java)
                    // Filter for only this specific pair
                    val filtered = allMsgs.filter { 
                        (it.senderId == currentUserId && it.receiverId == otherUserId) ||
                        (it.senderId == otherUserId && it.receiverId == currentUserId)
                    }
                    _messages.value = filtered
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        messageListener?.remove()
    }
}
