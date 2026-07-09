package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.grace.campusmarketplace.model.Order
import com.grace.campusmarketplace.ui.components.OrderStatusChip
import com.grace.campusmarketplace.viewmodel.AuthViewModel
import com.grace.campusmarketplace.viewmodel.OrderState
import com.grace.campusmarketplace.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(
    navController: NavController,
    orderViewModel: OrderViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val myOrders by orderViewModel.myOrders.collectAsState()
    val currentProfile by authViewModel.currentProfile.collectAsState()
    val orderState by orderViewModel.orderState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(currentProfile) {
        currentProfile?.let {
            orderViewModel.listenToMyOrders(it.uid)
        }
    }

    LaunchedEffect(orderState) {
        if (orderState is OrderState.Success) {
            snackbarHostState.showSnackbar((orderState as OrderState.Success).message)
            orderViewModel.resetState()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("My Orders", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4A148C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        if (myOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No orders found", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(myOrders) { order ->
                    OrderItemCard(order = order, orderViewModel = orderViewModel)
                }
            }
        }
    }
}

@Composable
fun OrderItemCard(order: Order, orderViewModel: OrderViewModel) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(order.timestamp))
    var showRatingDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = order.productImageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(70.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                    val totalOrderPrice = order.price + order.deliveryFee
                    Text("Total: Ksh $totalOrderPrice", color = Color(0xFF4A148C), fontWeight = FontWeight.Bold)
                    Text("Payment: ${order.paymentStatus}", style = MaterialTheme.typography.bodySmall, color = if(order.paymentStatus == "PAID_TO_ADMIN") Color(0xFF4CAF50) else Color.Gray)
                }
                OrderStatusChip(status = order.status)
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.5f))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Ordered: $dateString", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text("Method: ${order.deliveryMethod}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    if (order.deliveryMethod == "Home Delivery") {
                        Text("Address: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("Delivery Fee: Ksh ${order.deliveryFee}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                
                if (order.status == "COMPLETED") {
                    if (order.rating == 0) {
                        OutlinedButton(
                            onClick = { showRatingDialog = true },
                            border = BorderStroke(1.dp, Color(0xFF4A148C)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Rate Item", color = Color(0xFF4A148C), fontSize = 12.sp)
                        }
                    } else {
                        Row {
                            repeat(5) { index ->
                                Icon(
                                    imageVector = if (index < order.rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                                    contentDescription = null,
                                    tint = if (index < order.rating) Color(0xFFFFB300) else Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (order.status == "READY") {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { orderViewModel.updateOrderStatus(order, "COMPLETED") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Confirm Receipt", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showRatingDialog) {
        RatingDialog(
            onDismiss = { showRatingDialog = false },
            onSubmit = { rating, review ->
                orderViewModel.submitRating(order, rating, review)
                showRatingDialog = false
            }
        )
    }
}

@Composable
fun RatingDialog(onDismiss: () -> Unit, onSubmit: (Int, String) -> Unit) {
    var rating by remember { mutableIntStateOf(5) }
    var review by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate your purchase", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("How was the item and the service?", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(5) { index ->
                        IconButton(onClick = { rating = index + 1 }) {
                            Icon(
                                imageVector = if (index < rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = if (index < rating) Color(0xFFFFB300) else Color.Gray,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = review,
                    onValueChange = { review = it },
                    label = { Text("Write a short review") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4A148C),
                        focusedLabelColor = Color(0xFF4A148C)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, review) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C))
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}
