package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.grace.campusmarketplace.components.AppBottomBar
import com.grace.campusmarketplace.components.AppDrawer
import com.grace.campusmarketplace.model.Product
import com.grace.campusmarketplace.model.UserRole
import com.grace.campusmarketplace.navigation.Screen
import com.grace.campusmarketplace.ui.components.LogoutDialog
import com.grace.campusmarketplace.viewmodel.AuthState
import com.grace.campusmarketplace.viewmodel.AuthViewModel
import com.grace.campusmarketplace.viewmodel.ProductState
import com.grace.campusmarketplace.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel? = null,
    productViewModel: ProductViewModel? = null
) {
    val authState = authViewModel?.authState?.collectAsState()?.value ?: AuthState.Idle
    val profile = authViewModel?.currentProfile?.collectAsState()?.value
    val productState = productViewModel?.productState?.collectAsState()?.value ?: ProductState.Idle
    val products = productViewModel?.products?.collectAsState()?.value ?: emptyList()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(authState) {
        if (authState is AuthState.Logout) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Default to a guest-like view if profile is null for preview purposes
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
                },
                onLogoutClick = {
                    scope.launch { drawerState.close() }
                    showLogoutDialog = true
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
                                BadgedBox(badge = { Badge { Text("3") } }) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                                }
                            }
                            IconButton(onClick = { navController.navigate(Screen.Cart.route) }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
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
            bottomBar = {
                AppBottomBar(
                    currentRoute = Screen.Dashboard.route,
                    onDashboardClicked = { /* Already here */ },
                    onUploadClicked = { navController.navigate(Screen.UploadProduct.route) },
                    onProfileClicked = { navController.navigate(Screen.Profile.route) }
                )
            }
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
                        CategoryList()
                        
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
                    is ProductState.Error -> {
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                            Text(
                                text = (productState as ProductState.Error).message,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    else -> {
                        if (products.isEmpty() && productState !is ProductState.Loading) {
                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                                EmptyStateView()
                            }
                        } else {
                            items(products) { product ->
                                ModernProductCard(product = product) {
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
                authViewModel?.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    val navController = androidx.navigation.compose.rememberNavController()
    val mockProducts = listOf(
        Product(
            id = "1",
            name = "HP EliteBook 840 G5",
            price = 45000.0,
            category = "Tech",
            imageUrl = "https://example.com/laptop.jpg",
            averageRating = 4.5,
            ratingCount = 10
        ),
        Product(
            id = "2",
            name = "Organic Chemistry Textbook",
            price = 2500.0,
            category = "Books",
            imageUrl = "https://example.com/book.jpg",
            averageRating = 4.8,
            ratingCount = 5
        ),
        Product(
            id = "3",
            name = "Study Desk Lamp",
            price = 1200.0,
            category = "Home",
            imageUrl = "https://example.com/lamp.jpg",
            averageRating = 4.0,
            ratingCount = 15
        ),
        Product(
            id = "4",
            name = "Gaming Mouse",
            price = 3500.0,
            category = "Tech",
            imageUrl = "https://example.com/mouse.jpg",
            averageRating = 4.2,
            ratingCount = 8
        )
    )

    com.grace.campusmarketplace.ui.Theme.CampusMarketplaceTheme {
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
                            IconButton(onClick = { }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF4A148C))
                            }
                        },
                        actions = {
                            IconButton(onClick = { }) {
                                BadgedBox(badge = { Badge { Text("3") } }) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                                }
                            }
                            IconButton(onClick = { }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                    SearchBar(
                        query = "",
                        onQueryChange = { },
                        onSearch = { },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            },
            bottomBar = {
                AppBottomBar(
                    currentRoute = Screen.Dashboard.route,
                    onDashboardClicked = { },
                    onUploadClicked = { },
                    onProfileClicked = { }
                )
            }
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
                        CategoryList()
                        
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

                items(mockProducts) { product ->
                    ModernProductCard(product = product) { }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Inventory2, 
            contentDescription = null, 
            modifier = Modifier.size(64.dp),
            tint = Color.LightGray
        )
        Text("No products found", color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        placeholder = { Text("Search products...", color = Color.Gray) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF4A148C)) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = null)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        )
    )
}

@Composable
fun CategoryList() {
    val categories = listOf(
        CategoryItem("Books", Icons.Default.MenuBook, Color(0xFFE3F2FD), Color(0xFF1976D2)),
        CategoryItem("Tech", Icons.Default.Laptop, Color(0xFFF3E5F5), Color(0xFF7B1FA2)),
        CategoryItem("Home", Icons.Default.Weekend, Color(0xFFFFF3E0), Color(0xFFF57C00)),
        CategoryItem("Fashion", Icons.Default.Checkroom, Color(0xFFE8F5E9), Color(0xFF388E3C)),
        CategoryItem("More", Icons.Default.GridView, Color(0xFFFCE4EC), Color(0xFFC2185B))
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(end = 16.dp)
    ) {
        items(categories) { category ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { /* Filter logic */ }
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(category.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.name,
                        tint = category.accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = category.name, 
                    style = MaterialTheme.typography.labelLarge, 
                    modifier = Modifier.padding(top = 8.dp),
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
            }
        }
    }
}

data class CategoryItem(val name: String, val icon: ImageVector, val bgColor: Color, val accentColor: Color)

@Composable
fun ModernProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = android.R.drawable.ic_menu_gallery),
                    error = painterResource(id = android.R.drawable.ic_menu_report_image)
                )
                
                // Favorite Button Overlay
                IconButton(
                    onClick = { /* Toggle Favorite */ },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Red)
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.Black
                )
                
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (product.isService) "Chat to Negotiate" else "Ksh ${product.price}",
                        style = if (product.isService) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                        color = if (product.isService) Color(0xFF4A148C) else Color(0xFF2E7D32),
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                    Text(
                        text = " ${if (product.ratingCount > 0) String.format(Locale.getDefault(), "%.1f", product.averageRating) else "No ratings"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1976D2),
                        modifier = Modifier
                            .background(Color(0xFFE3F2FD), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
