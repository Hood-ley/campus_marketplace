package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.grace.campusmarketplace.model.Complaint
import com.grace.campusmarketplace.model.Order
import com.grace.campusmarketplace.navigation.Screen
import com.grace.campusmarketplace.ui.Theme.CampusMarketplaceTheme
import com.grace.campusmarketplace.ui.components.OrderStatusChip
import com.grace.campusmarketplace.ui.components.PaymentStatusSection
import com.grace.campusmarketplace.viewmodel.ComplaintViewModel
import com.grace.campusmarketplace.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPortalScreen(
    navController: NavController,
    orderViewModel: OrderViewModel? = null,
    complaintViewModel: ComplaintViewModel? = null
) {
    val allOrders = orderViewModel?.allOrders?.collectAsState()?.value ?: emptyList()
    val complaints = complaintViewModel?.complaints?.collectAsState()?.value ?: emptyList()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        orderViewModel?.listenToAllOrders()
        complaintViewModel?.fetchAllComplaints()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Portal", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4A148C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF4A148C),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color(0xFF4A148C)
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Orders") },
                    icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Complaints") },
                    icon = { Icon(Icons.Default.Gavel, contentDescription = null) }
                )
            }

            if (selectedTab == 0) {
                OrderManagementSection(allOrders, orderViewModel, navController)
            } else {
                ComplaintsSection(complaints, complaintViewModel, navController)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminPortalScreenPreview() {
    val navController = rememberNavController()
    val mockOrders = listOf(
        Order(
            id = "order1",
            productName = "HP EliteBook 840",
            buyerName = "John Doe",
            sellerName = "Grace Tech",
            price = 45000.0,
            deliveryFee = 500.0,
            status = "PENDING",
            paymentStatus = "UNPAID"
        ),
        Order(
            id = "order2",
            productName = "Canvas Painting",
            buyerName = "Jane Smith",
            sellerName = "Art Studio",
            price = 2500.0,
            deliveryFee = 200.0,
            status = "COMPLETED",
            paymentStatus = "PAID_TO_ADMIN"
        )
    )
    
    val mockComplaints = listOf(
        Complaint(
            id = "comp1",
            userName = "Alice Brown",
            targetName = "Order #84021",
            message = "The item received is different from the description.",
            status = "PENDING"
        )
    )

    CampusMarketplaceTheme {
        // We can't easily mock the state flows here without more setup, 
        // but we can pass the lists to the sections directly for previewing purposes
        // if we modify the AdminPortalScreen to accept data directly or use a dummy viewmodel.
        // For now, let's just show the Management section with mock data.
        
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Admin Portal (Preview)", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C)) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                OrderManagementSection(
                    allOrders = mockOrders,
                    orderViewModel = null,
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun OrderManagementSection(
    allOrders: List<Order>,
    orderViewModel: OrderViewModel?,
    navController: NavController
) {
    if (allOrders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No orders to manage", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(allOrders) { order ->
                AdminOrderCard(
                    order = order,
                    onVerifyPayment = { orderViewModel?.updatePaymentStatus(order.id, "PAID_TO_ADMIN") },
                    onReleasePayout = { orderViewModel?.updatePaymentStatus(order.id, "PAID_TO_SELLER") },
                    onChatWithBuyer = { navController.navigate(Screen.Chat.createRoute(order.buyerId)) },
                    onChatWithSeller = { navController.navigate(Screen.Chat.createRoute(order.sellerId)) }
                )
            }
        }
    }
}


@Composable
fun ComplaintsSection(
    complaints: List<Complaint>,
    complaintViewModel: ComplaintViewModel?,
    navController: NavController
) {
    if (complaints.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                Text("No complaints found", color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(complaints) { complaint ->
                AdminComplaintCard(
                    complaint = complaint,
                    onResolve = { complaintViewModel?.updateComplaintStatus(complaint.id, "RESOLVED") },
                    onChatWithUser = { navController.navigate(Screen.Chat.createRoute(complaint.userId)) }
                )
            }
        }
    }
}


@Composable
fun AdminComplaintCard(
    complaint: Complaint,
    onResolve: () -> Unit,
    onChatWithUser: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(complaint.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Complaint from ${complaint.userName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(dateString, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Surface(
                    color = if (complaint.status == "PENDING") Color(0xFFFFB300).copy(alpha = 0.1f) else Color(0xFF4CAF50).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = complaint.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (complaint.status == "PENDING") Color(0xFFFFB300) else Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Regarding: ${complaint.targetName}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = complaint.message,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onChatWithUser,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chat User")
                }
                
                if (complaint.status == "PENDING") {
                    Button(
                        onClick = onResolve,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Mark Resolved")
                    }
                }
            }
        }
    }
}


@Composable
fun AdminOrderCard(
    order: Order,
    onVerifyPayment: () -> Unit,
    onReleasePayout: () -> Unit,
    onChatWithBuyer: () -> Unit,
    onChatWithSeller: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(order.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(order.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Order ID: ${order.id.takeLast(8)}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Price: Ksh ${order.price}", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                    Text("Deliv: Ksh ${order.deliveryFee}", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                    val totalOrderPrice = order.price + order.deliveryFee
                    Text("Total: Ksh $totalOrderPrice", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            // Communication Section
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Buyer Column
                Column(modifier = Modifier.weight(1f).background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp)).padding(8.dp)) {
                    Text("Buyer", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(order.buyerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onChatWithBuyer,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chat Buyer", style = MaterialTheme.typography.labelSmall)
                    }
                }
                
                // Seller Column
                Column(modifier = Modifier.weight(1f).background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp)).padding(8.dp)) {
                    Text("Seller", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(order.sellerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onChatWithSeller,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chat Seller", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Status: ", style = MaterialTheme.typography.bodySmall)
                OrderStatusChip(order.status)
                Spacer(modifier = Modifier.width(16.dp))
                PaymentStatusSection(order.paymentStatus)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            when {
                order.paymentStatus == "UNPAID" -> {
                    val totalOrderPrice = order.price + order.deliveryFee
                    Button(
                        onClick = onVerifyPayment,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Confirm Ksh $totalOrderPrice Received", fontWeight = FontWeight.Bold)
                    }
                }
                order.status == "COMPLETED" && order.paymentStatus == "PAID_TO_ADMIN" -> {
                    val platformFee = order.price * 0.20
                    val sellerPayout = order.price - platformFee + order.deliveryFee
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF3E5F5), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text("Payout Breakdown", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Product Price:", style = MaterialTheme.typography.bodySmall)
                            Text("Ksh ${order.price}", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Platform Tax (20%):", style = MaterialTheme.typography.bodySmall)
                            Text("- Ksh ${String.format(Locale.getDefault(), "%.2f", platformFee)}", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery Fee:", style = MaterialTheme.typography.bodySmall)
                            Text("+ Ksh ${order.deliveryFee}", style = MaterialTheme.typography.bodySmall)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Seller Payout:", fontWeight = FontWeight.Bold)
                            Text("Ksh ${String.format(Locale.getDefault(), "%.2f", sellerPayout)}", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = onReleasePayout,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Confirm Payout Released", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                order.paymentStatus == "PAID_TO_SELLER" -> {
                    Surface(
                        color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Transaction Fully Completed",
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                else -> {
                    Text(
                        "Action Required: " + when(order.status) {
                            "PENDING", "ACCEPTED", "READY" -> "Wait for transaction to progress"
                            else -> "No pending admin action"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

