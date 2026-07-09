package com.grace.campusmarketplace.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grace.campusmarketplace.ui.Screens.*
import com.grace.campusmarketplace.viewmodel.CartViewModel

@Composable
fun CampusMarketplaceNavGraph(
    navController: NavHostController
) {
    val authViewModel: com.grace.campusmarketplace.viewmodel.AuthViewModel = viewModel()
    val productViewModel: com.grace.campusmarketplace.viewmodel.ProductViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }

        // Onboarding Screen
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController)
        }

        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(navController, authViewModel)
        }

        // Register Screen
        composable(Screen.Register.route) {
            RegisterScreen(navController, authViewModel)
        }

        // Forgot Password Screen
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController)
        }

        // Dashboard Screen
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController, authViewModel, productViewModel)
        }

        // Logout Screen
        composable(Screen.Logout.route) {
            LogoutScreen(navController)
        }

        // Profile Screen
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }

        // Edit Profile Screen
        composable(Screen.EditProfile.route) {
            EditProfileScreen(navController)
        }

        // Upload Product Screen
        composable(Screen.UploadProduct.route) {
            UploadProductsScreen(navController)
        }

        // Product Detail Screen
        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                }
            )
        ) { backStack ->
            val productId = backStack.arguments?.getString("productId") ?: ""
            ProductDetailScreen(navController, productId, cartViewModel = cartViewModel)
        }

        // Edit Product Screen
        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                }
            )
        ) { backStack ->
            val productId = backStack.arguments?.getString("productId") ?: ""
            EditProductScreen(navController, productId)
        }

        // Search Results
        composable(
            route = Screen.SearchResults.route,
            arguments = listOf(navArgument("query") { type = NavType.StringType })
        ) { backStack ->
            val query = backStack.arguments?.getString("query") ?: ""
            SearchResultsScreen(navController, query)
        }

        // Cart
        composable(Screen.Cart.route) {
            CartScreen(navController, cartViewModel = cartViewModel)
        }

        // Checkout
        composable(Screen.Checkout.route) {
            CheckoutScreen(navController, cartViewModel = cartViewModel)
        }

        // Order History
        composable(Screen.OrderHistory.route) {
            OrderHistoryScreen(navController)
        }

        // Favorites
        composable(Screen.Favorites.route) {
            FavoritesScreen(navController)
        }

        // Messages
        composable(Screen.Messages.route) {
            MessagesScreen(navController)
        }

        // Chat
        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("receiverId") { type = NavType.StringType })
        ) { backStack ->
            val receiverId = backStack.arguments?.getString("receiverId") ?: ""
            ChatScreen(navController, receiverId)
        }

        // Notifications
        composable(Screen.Notifications.route) {
            NotificationsScreen(navController)
        }

        // Settings
        composable(Screen.Settings.route) {
            SettingsScreen(navController)
        }

        // Help
        composable(Screen.Help.route) {
            HelpScreen(navController)
        }

        // About
        composable(Screen.About.route) {
            AboutUsScreen(navController)
        }

        // Feedback
        composable(Screen.Feedback.route) {
            FeedbackScreen(navController)
        }

        // Manage Orders (Seller)
        composable(Screen.ManageOrders.route) {
            ManageOrdersScreen(navController)
        }

        // My Products (Seller)
        composable(Screen.MyProducts.route) {
            MyProductsScreen(navController)
        }

        // Admin Portal
        composable(Screen.AdminPortal.route) {
            AdminPortalScreen(navController)
        }

        // Complaint Screen
        composable(
            route = Screen.Complaint.route,
            arguments = listOf(
                navArgument("targetId") { type = NavType.StringType },
                navArgument("targetName") { type = NavType.StringType }
            )
        ) { backStack ->
            val targetId = backStack.arguments?.getString("targetId") ?: ""
            val targetName = backStack.arguments?.getString("targetName") ?: ""
            ComplaintScreen(navController, targetId, targetName)
        }
    }
}
