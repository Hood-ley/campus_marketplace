package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.grace.campusmarketplace.navigation.Screen
import com.grace.campusmarketplace.model.Order
import com.grace.campusmarketplace.viewmodel.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String,
    viewModel: ProductViewModel = viewModel(),
    orderViewModel: OrderViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Favorites state
    val favoriteIds by favoritesViewModel.favoriteProductIds.collectAsState()
    val isFavorite = favoriteIds.contains(productId)

    // Delivery selection state
    var selectedDeliveryMethod by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }

    val productState by viewModel.productState.collectAsState()
    val orderState by orderViewModel.orderState.collectAsState()
    val currentProfile by authViewModel.currentProfile.collectAsState()

    LaunchedEffect(productId) {
        viewModel.fetchProductById(productId)
    }

    LaunchedEffect(productState) {
        if (productState is ProductState.ProductLoaded) {
            val product = (productState as ProductState.ProductLoaded).product
            if (selectedDeliveryMethod.isEmpty()) {
                selectedDeliveryMethod = if (product.schoolPickup) "School Pickup" else "Home Delivery"
            }
        }
    }

    LaunchedEffect(orderState) {
        if (orderState is OrderState.Success) {
            snackbarHostState.showSnackbar((orderState as OrderState.Success).message)
            orderViewModel.resetState()
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Dashboard.route) { inclusive = true }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Product") },
            text = { Text("Are you sure you want to delete this product?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteProduct(productId)
                    showDeleteDialog = false
                    navController.popBackStack()
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Dismiss") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Product Details", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4A148C))
                    }
                },
                actions = {
                    if (productState is ProductState.ProductLoaded) {
                        val product = (productState as ProductState.ProductLoaded).product
                        IconButton(onClick = { favoritesViewModel.toggleFavorite(product) }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color.Red else Color(0xFF4A148C)
                            )
                        }
                    }
                    IconButton(onClick = { navController.navigate(Screen.Cart.route) }) {
                        val cartItems by cartViewModel.cartItems.collectAsState()
                        BadgedBox(
                            badge = {
                                if (cartItems.isNotEmpty()) {
                                    Badge(containerColor = Color.Red) {
                                        Text(cartItems.size.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart", tint = Color(0xFF4A148C))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            if (productState is ProductState.ProductLoaded) {
                val product = (productState as ProductState.ProductLoaded).product
                val cartItems by cartViewModel.cartItems.collectAsState()
                val isInCart = cartItems.any { it.id == product.id }
                
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (!isInCart) {
                                    cartViewModel.addToCart(product)
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Added to cart",
                                            actionLabel = "View Cart",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            navController.navigate(Screen.Cart.route)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isInCart) Color.Gray else Color(0xFF4A148C)),
                            enabled = !isInCart
                        ) {
                            Text(
                                text = if (isInCart) "In Cart" else "Add to Cart",
                                color = if (isInCart) Color.Gray else Color(0xFF4A148C),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Button(
                            onClick = {
                                if (product.isService) {
                                    navController.navigate(Screen.Chat.createRoute(product.sellerId))
                                } else {
                                    val profile = currentProfile
                                    if (profile != null) {
                                        // For Direct Buy, we navigate to checkout with this single item
                                        cartViewModel.clearCart()
                                        cartViewModel.addToCart(product)
                                        navController.navigate(Screen.Checkout.route)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C))
                        ) {
                            Text(
                                if (product.isService) "Chat to Negotiate" else "Buy Now",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color.White
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (productState) {
                is ProductState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF4A148C))
                }
                is ProductState.Error -> {
                    Text(
                        text = (productState as ProductState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is ProductState.ProductLoaded -> {
                    val product = (productState as ProductState.ProductLoaded).product
                    val isOwner = currentProfile?.uid == product.sellerId

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column {
                                AsyncImage(
                                    model = product.imageUrl,
                                    contentDescription = product.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentScale = ContentScale.Crop
                                )

                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (product.isService) "Service" else "Ksh ${product.price}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color(0xFF4A148C),
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (product.ratingCount > 0) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically, 
                                            modifier = Modifier
                                                .padding(vertical = 4.dp)
                                                .clickable { 
                                                    navController.navigate(Screen.OrderHistory.route) 
                                                }
                                        ) {
                                            repeat(5) { index ->
                                                Icon(
                                                    imageVector = if (index < product.averageRating.toInt()) Icons.Default.Star else Icons.Outlined.StarOutline,
                                                    contentDescription = null,
                                                    tint = if (index < product.averageRating.toInt()) Color(0xFFFFB300) else Color.Gray,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "${String.format(Locale.getDefault(), "%.1f", product.averageRating)} (${product.ratingCount} reviews) - View in Orders",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF4A148C),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "No reviews yet. Buy and be the first to rate!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = product.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Delivery Selection Section
                        Text(
                            text = "Choose Delivery Method",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A148C)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Column {
                            if (product.schoolPickup) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedDeliveryMethod = "School Pickup" }) {
                                    RadioButton(
                                        selected = selectedDeliveryMethod == "School Pickup",
                                        onClick = { selectedDeliveryMethod = "School Pickup" },
                                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF4A148C))
                                    )
                                    Text("School Pickup")
                                }
                            }
                            if (product.homeDelivery) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedDeliveryMethod = "Home Delivery" }) {
                                    RadioButton(
                                        selected = selectedDeliveryMethod == "Home Delivery",
                                        onClick = { selectedDeliveryMethod = "Home Delivery" },
                                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF4A148C))
                                    )
                                    Text("Home Delivery")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("Delivery Address / Pickup Location") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4A148C),
                                focusedLabelColor = Color(0xFF4A148C),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Payment Method Section
                        Text(
                            text = "Payment Method",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A148C)
                        )
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF4A148C))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Payment on Delivery",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                navController.navigate(Screen.Complaint.createRoute(product.id, product.name))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Report an Issue / Place Complaint", color = Color.DarkGray)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        if (isOwner) {
                            TextButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Delete Product", color = Color.Red)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(80.dp)) // Extra space for bottom bar
                    }
                }
                else -> {}
            }
        }
    }
}

