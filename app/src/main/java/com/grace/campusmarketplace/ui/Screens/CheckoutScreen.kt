package com.grace.campusmarketplace.ui.Screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import java.util.Locale
import com.grace.campusmarketplace.model.Order
import com.grace.campusmarketplace.navigation.Screen
import com.grace.campusmarketplace.viewmodel.AuthViewModel
import com.grace.campusmarketplace.viewmodel.CartViewModel
import com.grace.campusmarketplace.viewmodel.OrderState
import com.grace.campusmarketplace.viewmodel.OrderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navController: NavController,
    cartViewModel: CartViewModel = viewModel(),
    orderViewModel: OrderViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val totalPrice = cartViewModel.getTotalPrice()
    val orderState by orderViewModel.orderState.collectAsState()
    val currentProfile by authViewModel.currentProfile.collectAsState()
    val context = LocalContext.current

    var deliveryMethod by remember { mutableStateOf("School Pickup") }
    var address by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf(1f) } // 1km to 5km

    val deliveryFee = if (deliveryMethod == "Home Delivery") {
        when {
            distance <= 1f -> 50.0
            distance <= 2f -> 100.0
            distance <= 3f -> 150.0
            else -> 200.0
        }
    } else 0.0

    val finalTotal = totalPrice + deliveryFee

    LaunchedEffect(orderState) {
        if (orderState is OrderState.Success) {
            Toast.makeText(context, (orderState as OrderState.Success).message, Toast.LENGTH_SHORT).show()
            cartViewModel.clearCart()
            orderViewModel.resetState()
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Dashboard.route) { inclusive = true }
            }
        } else if (orderState is OrderState.Error) {
            Toast.makeText(context, (orderState as OrderState.Error).message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Order Summary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            cartItems.forEach { product ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(product.name, modifier = Modifier.weight(1f))
                    Text("Ksh ${product.price}")
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Subtotal", fontWeight = FontWeight.Bold)
                Text("Ksh $totalPrice", fontWeight = FontWeight.Bold)
            }
            if (deliveryMethod == "Home Delivery") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Delivery Fee", fontWeight = FontWeight.Bold)
                    Text("Ksh $deliveryFee", fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text("Ksh $finalTotal", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Payment Instructions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Please send Ksh $finalTotal via M-Pesa to:", fontWeight = FontWeight.Bold)
                    Text("Paybill/Number: 0718599913", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF4A148C), fontWeight = FontWeight.Bold)
                    Text("Name: Campus Marketplace Admin", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Once paid, place your order. Our admin will verify and release funds to the seller upon delivery.", style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Delivery Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = deliveryMethod == "School Pickup", onClick = { deliveryMethod = "School Pickup" })
                Text("School Pickup (Free)")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = deliveryMethod == "Home Delivery", onClick = { deliveryMethod = "Home Delivery" })
                Text("Home Delivery (Ksh 50 - 200)")
            }

            if (deliveryMethod == "Home Delivery") {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Hostel/Room Number / Estate") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text("Estimated Distance: ${String.format("%.1f", distance)} km", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = distance,
                    onValueChange = { distance = it },
                    valueRange = 0.5f..5f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF4A148C),
                        activeTrackColor = Color(0xFF4A148C)
                    )
                )
                Text("Delivery fee is calculated based on distance from school.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (orderState is OrderState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = {
                        val profile = currentProfile
                        if (profile != null) {
                            cartItems.forEach { product ->
                                val order = Order(
                                    productId = product.id,
                                    productName = product.name,
                                    productImageUrl = product.imageUrl,
                                    buyerId = profile.uid,
                                    buyerName = profile.fullname,
                                    sellerId = product.sellerId,
                                    sellerName = product.sellerName,
                                    price = product.price,
                                    deliveryFee = if (deliveryMethod == "Home Delivery") deliveryFee / cartItems.size else 0.0,
                                    deliveryMethod = deliveryMethod,
                                    deliveryAddress = if (deliveryMethod == "Home Delivery") address else "Campus Pickup",
                                    isService = product.isService
                                )
                                orderViewModel.placeOrder(order)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Place Order")
                }
            }
        }
    }
}
