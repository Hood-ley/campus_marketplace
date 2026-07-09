package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.grace.campusmarketplace.model.Order
import com.grace.campusmarketplace.viewmodel.AuthViewModel
import com.grace.campusmarketplace.viewmodel.OrderViewModel
import com.grace.campusmarketplace.ui.components.OrderStatusChip
import com.grace.campusmarketplace.ui.components.PaymentStatusSection
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Inventory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageOrdersScreen(
    navController: NavController,
    orderViewModel: OrderViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val incomingOrders by orderViewModel.incomingOrders.collectAsState()
    val currentProfile by authViewModel.currentProfile.collectAsState()
    
    var showRejectDialog by remember { mutableStateOf(false) }
    var selectedOrderForRejection by remember { mutableStateOf<Order?>(null) }

    LaunchedEffect(currentProfile) {
        currentProfile?.let {
            orderViewModel.listenToIncomingOrders(it.uid)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Incoming Orders", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (incomingOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No incoming orders", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(incomingOrders) { order ->
                    IncomingOrderItemCard(
                        order = order,
                        onAccept = { orderViewModel.updateOrderStatus(order, "ACCEPTED") },
                        onReject = { 
                            selectedOrderForRejection = order
                            showRejectDialog = true
                        },
                        onMarkReady = { orderViewModel.updateOrderStatus(order, "READY") },
                        onChat = {
                            navController.navigate("chat/${order.buyerId}/${order.buyerName}")
                        }
                    )
                }
            }
        }
    }

    if (showRejectDialog && selectedOrderForRejection != null) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Reject Order") },
            text = {
                Column {
                    Text("Please provide a reason for rejection (e.g. Out of Stock)")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        placeholder = { Text("Reason...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        orderViewModel.rejectOrderWithReason(selectedOrderForRejection!!, reason)
                        showRejectDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Confirm Rejection")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun IncomingOrderItemCard(
    order: Order,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMarkReady: () -> Unit,
    onChat: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(order.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = order.productImageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Buyer: ${order.buyerName}", style = MaterialTheme.typography.bodySmall)
                    val totalOrderPrice = order.price + order.deliveryFee
                    Text("Total: Ksh $totalOrderPrice", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                OrderStatusChip(status = order.status)
            }
            
            if (order.status != "REJECTED" && order.status != "CANCELLED") {
                Spacer(modifier = Modifier.height(8.dp))
                PaymentStatusSection(order.paymentStatus)
            } else if (order.status == "REJECTED" && order.rejectionReason.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "Rejection Reason: ${order.rejectionReason}",
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            
            Text("Ordered: $dateString", style = MaterialTheme.typography.bodySmall)
            Text("Delivery: ${order.deliveryMethod}", style = MaterialTheme.typography.bodySmall)
            if (order.deliveryMethod == "Home Delivery") {
                Text("Address: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                Text("Delivery Fee: Ksh ${order.deliveryFee}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (order.status) {
                "PENDING" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onReject, 
                                modifier = Modifier.weight(1f), 
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject")
                            }
                            Button(onClick = onAccept, modifier = Modifier.weight(1f)) {
                                Text("Accept")
                            }
                        }
                        
                        if (order.isService) {
                            OutlinedButton(
                                onClick = onChat,
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, Color(0xFF4A148C))
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF4A148C))
                                Spacer(Modifier.width(8.dp))
                                Text("Chat to Negotiate", color = Color(0xFF4A148C))
                            }
                        }
                    }
                }
                "ACCEPTED" -> {
                    Column {
                        if (order.paymentStatus == "PAID_TO_ADMIN") {
                            Button(onClick = onMarkReady, modifier = Modifier.fillMaxWidth()) {
                                Text("Mark as Ready for Delivery")
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Waiting for Buyer Payment to Admin Escrow",
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                "READY" -> {
                    Text("Waiting for buyer to confirm receipt", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
                "COMPLETED" -> {
                    Column {
                        Text("Order Completed", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        if (order.paymentStatus == "PAID_TO_SELLER") {
                            Text("Payment has been released to your account", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4CAF50))
                        } else {
                            Text("Admin is processing your payout...", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFA500))
                        }
                    }
                }
            }
        }
    }
}
