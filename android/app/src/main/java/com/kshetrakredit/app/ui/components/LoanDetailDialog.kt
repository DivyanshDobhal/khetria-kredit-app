package com.kshetrakredit.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import com.kshetrakredit.app.ui.theme.TrustHigh

@Composable
fun LoanDetailDialog(
    loan: LoanRequest,
    isLender: Boolean,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onFundClick: () -> Unit
) {
    val context = LocalContext.current
    val progress = if (loan.amount > 0) (loan.amountFunded / loan.amount).toFloat().coerceIn(0f, 1f) else 0f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "लोन विवरण" else "Loan Details",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                IconButton(
                    onClick = {
                        val speechText = if (isHindi) {
                            "लोन राशि ${loan.amount.toInt()} रुपये। उद्देश्य: ${loan.purpose}। ब्याज दर: ${loan.interestRate} प्रतिशत।"
                        } else {
                            "Loan amount ${loan.amount.toInt()} Rupees. Purpose: ${loan.purpose}. Interest rate: ${loan.interestRate} percent."
                        }
                        onSpeak(speechText)
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak",
                        tint = PrimaryYellow
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    loan.borrower?.let {
                        TrustScoreBadge(score = it.trustScore)
                        CreditScoreBadge(score = it.creditScore)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "₹${String.format("%,.0f", loan.amount)} • ${loan.category}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${loan.interestRate}% p.a. • ${loan.repaymentTerm} ${if (isHindi) "माह" else "months"} • ${loan.status}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SecondaryOrange
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isHindi) "उद्देश्य:" else "Purpose:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Text(text = loan.purpose, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Borrower: ${loan.borrower?.name ?: "Verified Borrower"}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                if (!loan.collateral.isNullOrBlank() && loan.collateral != "None") {
                    Text(
                        text = "Collateral: ${loan.collateral}",
                        fontSize = 13.sp,
                        color = TrustHigh
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Funded ₹${String.format("%,.0f", loan.amountFunded)} / ₹${String.format("%,.0f", loan.amount)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = PrimaryYellow
                )

                if (!loan.fundings.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isHindi) "निवेशक योगदान:" else "Lender Contributions:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    loan.fundings.forEach { funding ->
                        Text(
                            text = "• ${funding.lender?.name ?: "Lender"}: ₹${String.format("%,.0f", funding.amount)}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!loan.repayments.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isHindi) "चुकौती अनुसूची:" else "Repayment Schedule:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    loan.repayments.forEach { rep ->
                        Text(
                            text = "• EMI #${rep.installmentNo}: ₹${String.format("%,.0f", rep.amount)} (${rep.status}) • Due ${rep.dueDate.take(10)}",
                            fontSize = 12.sp,
                            color = if (rep.status == "PAID") TrustHigh else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        val msg = "Hello! I am inquiring about Kshetra Kredit Loan #${loan.id.take(6)} for ${loan.purpose}"
                        WhatsAppHelper.openWhatsAppChat(context, loan.borrower?.phone, msg)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "WhatsApp",
                        tint = Color(0xFF25D366),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "WhatsApp पर संपर्क करें" else "Contact via WhatsApp")
                }
            }
        },
        confirmButton = {
            if (isLender && loan.status != "FUNDED" && loan.status != "REPAID") {
                Button(
                    onClick = onFundClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryYellow,
                        contentColor = Color(0xFF1E2022)
                    )
                ) {
                    Text(if (isHindi) "फंड करें" else "Fund Loan", fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(if (isHindi) "बंद करें" else "Close")
                }
            }
        },
        dismissButton = {
            if (isLender && loan.status != "FUNDED" && loan.status != "REPAID") {
                TextButton(onClick = onDismiss) {
                    Text(if (isHindi) "बंद करें" else "Close")
                }
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
