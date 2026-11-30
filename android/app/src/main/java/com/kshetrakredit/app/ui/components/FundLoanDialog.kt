package com.kshetrakredit.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.data.model.LoanRequest
import com.kshetrakredit.app.ui.theme.PrimaryYellow

@Composable
fun FundLoanDialog(
    loan: LoanRequest,
    walletBalance: Double,
    onDismiss: () -> Unit,
    onConfirmFund: (Double) -> Unit
) {
    val remaining = loan.amount - loan.amountFunded
    var amountText by remember { mutableStateOf(minOf(remaining, 5000.0).toInt().toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Fund This Loan",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Borrower: ${loan.borrower?.name ?: "Verified Borrower"}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Remaining to Fund: ₹${String.format("%,.0f", remaining)}",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Your Wallet Balance: ₹${String.format("%,.0f", walletBalance)}",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { char -> char.isDigit() }
                        errorMessage = null
                    },
                    label = { Text("Investment Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    isError = errorMessage != null
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(1000, 2000, 5000).forEach { preset ->
                        AssistChip(
                            onClick = {
                                if (preset <= remaining) amountText = preset.toString()
                            },
                            label = { Text("+₹$preset") }
                        )
                    }
                    AssistChip(
                        onClick = { amountText = remaining.toInt().toString() },
                        label = { Text("Max") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    when {
                        amount < 100 -> errorMessage = "Minimum investment is ₹100"
                        amount > remaining -> errorMessage = "Cannot exceed remaining ₹$remaining"
                        amount > walletBalance -> errorMessage = "Insufficient wallet balance"
                        else -> onConfirmFund(amount)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow, contentColor = Color(0xFF1E2022))
            ) {
                Text("Confirm Investment", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
