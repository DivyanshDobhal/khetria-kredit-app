package com.kshetrakredit.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.ui.theme.TrustHigh
import com.kshetrakredit.app.ui.theme.TrustLow
import com.kshetrakredit.app.ui.theme.TrustMedium

@Composable
fun TrustScoreBadge(score: Int, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when {
        score >= 75 -> Triple(TrustHigh.copy(alpha = 0.15f), TrustHigh, "High Trust")
        score >= 50 -> Triple(TrustMedium.copy(alpha = 0.15f), TrustMedium, "Medium")
        else -> Triple(TrustLow.copy(alpha = 0.15f), TrustLow, "Low Trust")
    }

    Row(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = "Trust Score",
            tint = textColor,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Trust: $score",
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CreditScoreBadge(score: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Color(0xFFE8F0FE), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "CIBIL: $score",
            color = Color(0xFF1967D2),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
