package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.grace.campusmarketplace.model.ChatMessage
import com.grace.campusmarketplace.model.UserProfile
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""
    
    var chats by remember { mutableStateOf<List<ChatSummary>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(currentUserId) {
        if (currentUserId.isEmpty()) return@LaunchedEffect
        
        // Listen for all messages involving current user
        db.collection("chats")
            .whereIn("senderId", listOf(currentUserId))
            .addSnapshotListener { snapshot1, _ ->
                db.collection("chats")
                    .whereIn("receiverId", listOf(currentUserId))
                    .addSnapshotListener { snapshot2, _ ->
                        val allMsgs = mutableListOf<ChatMessage>()
                        snapshot1?.toObjects(ChatMessage::class.java)?.let { allMsgs.addAll(it) }
                        snapshot2?.toObjects(ChatMessage::class.java)?.let { allMsgs.addAll(it) }
                        
                        // Group by other user
                        val grouped = allMsgs.groupBy { 
                            if (it.senderId == currentUserId) it.receiverId else it.senderId 
                        }
                        
                        val summaries = mutableListOf<ChatSummary>()
                        
                        // This is a bit inefficient for MVP, but works to get user names
                        grouped.forEach { (otherId, msgs) ->
                            val lastMsg = msgs.maxByOrNull { it.timestamp }
                            if (lastMsg != null) {
                                summaries.add(ChatSummary(otherId, "User $otherId", lastMsg.message, lastMsg.timestamp))
                            }
                        }
                        
                        // Fetch names for summaries
                        summaries.forEachIndexed { index, summary ->
                             db.collection("users").document(summary.otherId).get().addOnSuccessListener { doc ->
                                 val name = doc.getString("fullname") ?: "Unknown User"
                                 summaries[index] = summary.copy(otherName = name)
                                 chats = summaries.sortedByDescending { it.lastTimestamp }.toList()
                             }
                        }
                        
                        chats = summaries.sortedByDescending { it.lastTimestamp }
                        isLoading = false
                    }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Messages", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4A148C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8F8F8)
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF4A148C))
            }
        } else if (chats.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No messages yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(chats) { chat ->
                    ChatItem(chat) {
                        navController.navigate("chat/${chat.otherId}")
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                }
            }
        }
    }
}

data class ChatSummary(
    val otherId: String,
    val otherName: String,
    val lastMessage: String,
    val lastTimestamp: Long
)

@Composable
fun ChatItem(chat: ChatSummary, onClick: () -> Unit) {
    val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val timeString = dateFormat.format(Date(chat.lastTimestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color(0xFFE1BEE7)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF4A148C))
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.otherName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
            
            Text(
                text = chat.lastMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
