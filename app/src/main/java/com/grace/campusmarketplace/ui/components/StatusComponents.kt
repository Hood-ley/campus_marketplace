package com.grace.campusmarketplace.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun OrderStatusChip(status: String) {
    val color = when (status) {
        "PENDING" -> Color(0xFFFFA500)
        "ACCEPTED" -> Color(0xFF2196F3)
        "READY" -> Color(0xFF4CAF50)
        "COMPLETED" -> Color(0xFF9E9E9E)
        "REJECTED", "CANCELLED" -> Color.Red
        else -> Color.Gray
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PaymentStatusSection(status: String) {
    val (text, color) = when (status) {
        "UNPAID" -> "Buyer hasn't paid" to Color.Red
        "PAID_TO_ADMIN" -> "Paid to Escrow (Secure)" to Color(0xFF4CAF50)
        "PAID_TO_SELLER" -> "Payout Completed" to Color(0xFF2196F3)
        else -> "Unknown" to Color.Gray
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}
