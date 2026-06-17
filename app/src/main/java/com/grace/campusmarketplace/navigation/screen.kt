package com.grace.campusmarketplace.navigation


// defines paths to access composable screens
sealed class Screen(val route: String) {

    object Splash : Screen("splash")

    object Login : Screen("login")

    object Register : Screen("register")

    object ForgotPassword :
        Screen("forgot_password")

    object Dashboard :
        Screen("dashboard")

    object Logout : Screen("logout")

    object Profile : Screen("profile")

    object EditProfile : Screen("edit_profile")

    // Product details screen
    object ProductDetail :
        Screen("product_detail/{productId}") {

        fun createRoute(productId: String) =
            "product_detail/$productId"
    }

    // Upload product screen
    object UploadProduct :
        Screen("upload_product")

    // Edit product screen
    object EditProduct :
        Screen("edit_product/{productId}") {

        fun createRoute(productId: String) =
            "edit_product/$productId"
    }
}