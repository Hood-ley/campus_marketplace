package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String
) {
    var deliveryMethod by remember { mutableStateOf("School Pickup") }
    var address by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Product ID: $productId", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Laptop", style = MaterialTheme.typography.titleLarge)
                    Text(text = "Ksh 35,000", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Good condition laptop for students.")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Delivery Method", style = MaterialTheme.typography.titleMedium)

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = deliveryMethod == "School Pickup",
                    onClick = { deliveryMethod = "School Pickup" }
                )
                Text("School Pickup")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = deliveryMethod == "Home Delivery",
                    onClick = { deliveryMethod = "Home Delivery" }
                )
                Text("Home Delivery")
            }

            if (deliveryMethod == "Home Delivery") {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Delivery Address") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter your hostel or room number") }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { /* Handle request logic */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Request Item")
            }
        }
    }
}
