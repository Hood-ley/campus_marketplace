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

    object Onboarding : Screen("onboarding")
    object SearchResults : Screen("search_results/{query}") {
        fun createRoute(query: String) = "search_results/$query"
    }
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object OrderHistory : Screen("order_history")
    object Favorites : Screen("favorites")
    object Messages : Screen("messages")
    object Chat : Screen("chat/{receiverId}") {
        fun createRoute(receiverId: String) = "chat/$receiverId"
    }
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object Help : Screen("help")
    object About : Screen("about")
    object Feedback : Screen("feedback")
    object ManageOrders : Screen("manage_orders")
    object MyProducts : Screen("my_products")
    object AdminPortal : Screen("admin_portal")
    object Complaint : Screen("complaint/{targetId}/{targetName}") {
        fun createRoute(targetId: String, targetName: String) = "complaint/$targetId/$targetName"
    }
}