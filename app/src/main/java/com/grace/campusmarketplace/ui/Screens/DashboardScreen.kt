package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.grace.campusmarketplace.components.AppBottomBar
import com.grace.campusmarketplace.components.AppDrawer
import com.grace.campusmarketplace.ui.components.CategoryList
import com.grace.campusmarketplace.ui.components.EmptyStateView
import com.grace.campusmarketplace.ui.components.ModernProductCard
import com.grace.campusmarketplace.ui.components.SearchBar
import com.grace.campusmarketplace.model.Product
import com.grace.campusmarketplace.model.UserRole
import com.grace.campusmarketplace.navigation.Screen
import com.grace.campusmarketplace.ui.components.LogoutDialog
import com.grace.campusmarketplace.viewmodel.AuthState
import com.grace.campusmarketplace.viewmodel.AuthViewModel
import com.grace.campusmarketplace.viewmodel.ProductState
import com.grace.campusmarketplace.viewmodel.ProductViewModel
import com.grace.campusmarketplace.viewmodel.FavoritesViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel? = null,
    productViewModel: ProductViewModel? = null,
    orderViewModel: com.grace.campusmarketplace.viewmodel.OrderViewModel? = null,
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val authState = authViewModel?.authState?.collectAsState()?.value ?: AuthState.Idle
    val profile = authViewModel?.currentProfile?.collectAsState()?.value
    val productState = productViewModel?.productState?.collectAsState()?.value ?: ProductState.Idle
    val products = productViewModel?.products?.collectAsState()?.value ?: emptyList()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Start listening to notifications when profile is available
    LaunchedEffect(profile) {
        profile?.let {
            orderViewModel?.listenToNotifications(it.uid)
        }
    }

    LaunchedEffect(authState) {
        if (authState is AuthState.Logout) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val userProfile = profile ?: com.grace.campusmarketplace.model.UserProfile(
        uid = "preview",
        fullname = "Campus Student",
        email = "student@campus.edu",
        role = UserRole.STUDENT.name
    )
    
    val isSeller = userProfile.role.equals(UserRole.SELLER.name, ignoreCase = true) || 
                   userProfile.role.equals(UserRole.ADMIN.name, ignoreCase = true)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                profile = userProfile,
                currentRoute = Screen.Dashboard.route,
                onDashboardClick = { scope.launch { drawerState.close() } },
                onUploadClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.UploadProduct.route)
                },
                onProfileClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Profile.route)
                },
                onCartClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Cart.route)
                },
                onOrdersClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.OrderHistory.route)
                },
                onLogoutClick = {
                    scope.launch { drawerState.close() }
                    showLogoutDialog = true
                },
                onFavoritesClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Favorites.route)
                },
                onSettingsClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Settings.route)
                },
                onHelpClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Help.route)
                },
                onAboutClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.About.route)
                },
                onMessagesClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Messages.route)
                },
                onManageOrdersClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.ManageOrders.route)
                },
                onMyProductsClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.MyProducts.route)
                },
                onAdminPortalClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.AdminPortal.route)
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                    TopAppBar(
                        title = { 
                            Text(
                                "Campus Market", 
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF4A148C)
                            ) 
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF4A148C))
                            }
                        },
                        actions = {
                            IconButton(onClick = { navController.navigate(Screen.Notifications.route) }) {
                                val notifications = orderViewModel?.notifications?.collectAsState()?.value ?: emptyList()
                                val unreadCount = notifications.count { !it.isRead }
                                if (unreadCount > 0) {
                                    BadgedBox(badge = { Badge { Text(unreadCount.toString()) } }) {
                                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color(0xFF4A148C))
                                    }
                                } else {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color(0xFF4A148C))
                                }
                            }
                            IconButton(onClick = { navController.navigate(Screen.Cart.route) }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = Color(0xFF4A148C))
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onSearch = {
                            if (searchQuery.isNotBlank()) {
                                navController.navigate(Screen.SearchResults.createRoute(searchQuery))
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            },
            floatingActionButton = {
                if (isSeller) {
                    ExtendedFloatingActionButton(
                        onClick = { navController.navigate(Screen.UploadProduct.route) },
                        containerColor = Color(0xFF4A148C),
                        contentColor = Color.White,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Sell Item") }
                    )
                }
            },
        ) { paddingValues ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    Column {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                        CategoryList { categoryName ->
                            navController.navigate(Screen.SearchResults.createRoute(categoryName))
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "Popular Now",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }

                when (productState) {
                    is ProductState.Loading -> {
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFF4A148C))
                            }
                        }
                    }
                    else -> {
                        if (products.isEmpty()) {
                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                                EmptyStateView()
                            }
                        } else {
                            items(products) { product ->
                                ModernProductCard(
                                    product = product,
                                    favoritesViewModel = favoritesViewModel
                                ) {
                                    navController.navigate(Screen.ProductDetail.createRoute(product.id))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        LogoutDialog(
            onConfirm = {
                showLogoutDialog = false
                orderViewModel?.clearListeners()
                authViewModel?.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}
