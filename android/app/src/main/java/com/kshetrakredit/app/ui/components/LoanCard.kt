package com.kshetrakredit.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.data.model.LoanRequest
import com.kshetrakredit.app.ui.theme.PrimaryYellow
import com.kshetrakredit.app.ui.theme.SecondaryOrange

@Composable
fun LoanCard(
    loan: LoanRequest,
    isLender: Boolean,
    isHindi: Boolean,
    onSpeak: (String) -> Unit,
    onFundClick: () -> Unit
) {
    val context = LocalContext.current
    val progress = if (loan.amount > 0) (loan.amountFunded / loan.amount).toFloat().coerceIn(0f, 1f) else 0f
    val percentFunded = (progress * 100).toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Category & Trust Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PrimaryYellow.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = loan.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB27B00)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    loan.borrower?.let {
                        TrustScoreBadge(score = it.trustScore)
                        CreditScoreBadge(score = it.creditScore)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Amount & Borrower
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = if (isHindi) "ऋण राशि" else "Loan Amount",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "₹${String.format("%,.0f", loan.amount)}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${loan.interestRate}% p.a. • ${loan.repaymentTerm} ${if (isHindi) "माह" else "months"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SecondaryOrange
                    )
                    Text(
                        text = "Borrower: ${loan.borrower?.name ?: "Verified Farmer"}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Purpose & Audio TTS Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF7F8FA), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = loan.purpose,
                    modifier = Modifier.weight(1f),
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
                IconButton(
                    onClick = {
                        val speechText = if (isHindi) {
                            "लोन राशि ${loan.amount.toInt()} रुपये। उद्देश्य: ${loan.purpose}। ब्याज दर: ${loan.interestRate} प्रतिशत।"
                        } else {
                            "Loan amount ${loan.amount.toInt()} Rupees. Purpose: ${loan.purpose}. Interest rate: ${loan.interestRate} percent."
                        }
                        onSpeak(speechText)
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speak Purpose",
                        tint = PrimaryYellow
                    )
                }
            }

            // Collateral
            if (!loan.collateral.isNullOrBlank() && loan.collateral != "None") {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "🔒 Collateral: ${loan.collateral}",
                    fontSize = 12.sp,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Funded: ₹${String.format("%,.0f", loan.amountFunded)} ($percentFunded%)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Target: ₹${String.format("%,.0f", loan.amount)}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = PrimaryYellow,
                trackColor = Color(0xFFECEFF1)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Actions: WhatsApp & Fund
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        val msg = "Hello! I am inquiring about Kshetra Kredit Loan #${loan.id.take(6)} for ${loan.purpose}"
                        WhatsAppHelper.openWhatsAppChat(context, loan.borrower?.phone, msg)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp",
                        tint = Color(0xFF25D366),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 12.sp)
                }

                if (isLender && loan.status != "FUNDED" && loan.status != "REPAID") {
                    Button(
                        onClick = onFundClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryYellow,
                            contentColor = Color(0xFF1E2022)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isHindi) "फंड करें" else "Fund Loan", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(
                        color = if (loan.status == "FUNDED" || loan.status == "REPAID") Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = loan.status,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (loan.status == "FUNDED" || loan.status == "REPAID") Color(0xFF2E7D32) else SecondaryOrange
                        )
                    }
                }
            }
        }
    }
}
