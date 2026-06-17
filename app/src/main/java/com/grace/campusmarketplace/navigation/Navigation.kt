package com.grace.campusmarketplace.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.grace.campusmarketplace.ui.Screens.*

@Composable
fun CampusMarketplaceNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }

        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }

        // Register Screen
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }

        // Forgot Password Screen
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController)
        }

        // Dashboard Screen
        composable(Screen.Dashboard.route) {
            HomeScreen(navController)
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
            ProductDetailScreen(navController, productId)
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
    }
}
