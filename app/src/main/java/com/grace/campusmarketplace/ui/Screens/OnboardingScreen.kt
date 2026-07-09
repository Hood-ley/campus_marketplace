package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.grace.campusmarketplace.R
import com.grace.campusmarketplace.navigation.Screen

@Composable
fun OnboardingScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Background Glows
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = (-50).dp, y = 100.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE3F2FD), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 100.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF3E0), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Container
            Surface(
                modifier = Modifier
                    .size(160.dp)
                    .shadow(elevation = 20.dp, shape = RoundedCornerShape(32.dp), spotColor = Color(0xFF2D4696).copy(alpha = 0.2f)),
                shape = RoundedCornerShape(32.dp),
                color = Color.White
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_campus_market_logo),
                        contentDescription = "Logo",
                        modifier = Modifier.size(100.dp),
                        tint = Color(0xFF2D4696)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Title
            Text(
                text = "Campus\nMarketplace",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A237E),
                    lineHeight = 40.sp,
                    letterSpacing = (-1).sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tagline
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Buy", color = Color.Gray, fontSize = 16.sp)
                Box(modifier = Modifier.padding(horizontal = 8.dp).size(4.dp).background(Color(0xFFFFB74D), CircleShape))
                Text("Sell", color = Color.Gray, fontSize = 16.sp)
                Box(modifier = Modifier.padding(horizontal = 8.dp).size(4.dp).background(Color(0xFFFFB74D), CircleShape))
                Text("Connect", color = Color.Gray, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Divider
            Box(modifier = Modifier.width(40.dp).height(2.dp).background(Color(0xFFFFB74D), RoundedCornerShape(1.dp)))

            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle
            Text(
                text = "A marketplace built for students",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Pagination Dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(8.dp).background(Color(0xFFE0E0E0), CircleShape))
                Box(modifier = Modifier.size(8.dp).background(Color(0xFF2D4696), CircleShape))
                Box(modifier = Modifier.size(8.dp).background(Color(0xFFE0E0E0), CircleShape))
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Action Button (Optional, but usually needed in Onboarding)
            Button(
                onClick = { navController.navigate(Screen.Login.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D4696)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Get Started", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    val navController = androidx.navigation.compose.rememberNavController()
    com.grace.campusmarketplace.ui.Theme.CampusMarketplaceTheme {
        OnboardingScreen(navController = navController)
    }
}
