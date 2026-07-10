package com.grace.campusmarketplace.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.grace.campusmarketplace.navigation.Screen
import com.grace.campusmarketplace.ui.Theme.CampusMarketplaceTheme

@Composable
fun AppBottomBar(
    currentRoute: String?,
    onDashboardClicked: () -> Unit,
    onUploadClicked: () -> Unit,
    onProfileClicked: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.navigationBarsPadding()
    ) {
        val itemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color(0xFF4A148C),
            selectedTextColor = Color(0xFF4A148C),
            indicatorColor = Color(0xFFF3E5F5),
            unselectedIconColor = Color.Gray,
            unselectedTextColor = Color.Gray,
        )

        NavigationBarItem(
            colors = itemColors,
            selected = currentRoute == Screen.Dashboard.route,
            onClick = onDashboardClicked,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home") }
        )

        NavigationBarItem(
            colors = itemColors,
            selected = currentRoute == Screen.UploadProduct.route,
            onClick = onUploadClicked,
            icon = {
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = "Sell"
                )
            },
            label = { Text("Sell") }
        )

        NavigationBarItem(
            colors = itemColors,
            selected = currentRoute == Screen.Profile.route,
            onClick = onProfileClicked,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile"
                )
            },
            label = { Text("Profile") }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppBottomBarPreview() {
    CampusMarketplaceTheme {
        AppBottomBar(
            currentRoute = Screen.Dashboard.route,
            onDashboardClicked = {},
            onUploadClicked = {},
            onProfileClicked = {}
        )
    }
}
