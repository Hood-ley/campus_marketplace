package com.grace.campusmarketplace.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.grace.campusmarketplace.model.UserProfile
import com.grace.campusmarketplace.model.UserRole

@Composable
fun AppDrawer(
    profile: UserProfile?,
    currentRoute: String?,
    onDashboardClick: () -> Unit,
    onUploadClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onCartClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onMessagesClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onHelpClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onManageOrdersClick: () -> Unit = {},
    onMyProductsClick: () -> Unit = {},
    onAdminPortalClick: () -> Unit = {}
) {

    val isSeller = profile?.role?.equals(UserRole.SELLER.name, ignoreCase = true) == true
    val isAdmin = profile?.role?.equals(UserRole.ADMIN.name, ignoreCase = true) == true

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(20.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = profile?.fullname
                        ?.firstOrNull()
                        ?.toString()
                        ?.uppercase() ?: "U",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = profile?.fullname ?: "User",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Text(
                text = profile?.email ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        NavigationDrawerItem(
            label = { Text("Dashboard") },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
            selected = currentRoute == "dashboard",
            onClick = onDashboardClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        NavigationDrawerItem(
            label = { Text("My Cart") },
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
            selected = currentRoute == "cart",
            onClick = onCartClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        NavigationDrawerItem(
            label = { Text("Orders") },
            icon = { Icon(Icons.Default.History, contentDescription = null) },
            selected = currentRoute == "order_history",
            onClick = onOrdersClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        NavigationDrawerItem(
            label = { Text("Favorites") },
            icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
            selected = currentRoute == "favorites",
            onClick = onFavoritesClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        NavigationDrawerItem(
            label = { Text("Messages") },
            icon = { Icon(Icons.Default.Email, contentDescription = null) },
            selected = currentRoute == "messages",
            onClick = onMessagesClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        if (isSeller) {
            NavigationDrawerItem(
                label = { Text("Sell Item") },
                icon = { Icon(Icons.Default.CloudUpload, contentDescription = null) },
                selected = currentRoute == "upload_product",
                onClick = onUploadClick,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            
            NavigationDrawerItem(
                label = { Text("My Products") },
                icon = { Icon(Icons.Default.Inventory, contentDescription = null) },
                selected = currentRoute == "my_products",
                onClick = onMyProductsClick,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            NavigationDrawerItem(
                label = { Text("Manage Orders") },
                icon = { Icon(Icons.Default.ListAlt, contentDescription = null) },
                selected = currentRoute == "manage_orders",
                onClick = onManageOrdersClick,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        if (isAdmin) {
            NavigationDrawerItem(
                label = { Text("Admin Portal") },
                icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                selected = currentRoute == "admin_portal",
                onClick = onAdminPortalClick,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        NavigationDrawerItem(
            label = { Text("Settings") },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            selected = currentRoute == "settings",
            onClick = onSettingsClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        NavigationDrawerItem(
            label = { Text("Help & FAQ") },
            icon = { Icon(Icons.Default.Help, contentDescription = null) },
            selected = currentRoute == "help",
            onClick = onHelpClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        NavigationDrawerItem(
            label = { Text("About Us") },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            selected = currentRoute == "about",
            onClick = onAboutClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 12.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        )

        NavigationDrawerItem(
            label = { Text("Logout") },
            icon = { Icon(Icons.Default.Logout, contentDescription = null) },
            selected = false,
            onClick = onLogoutClick,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedTextColor = MaterialTheme.colorScheme.error,
                unselectedIconColor = MaterialTheme.colorScheme.error
            )
        )
    }
}
