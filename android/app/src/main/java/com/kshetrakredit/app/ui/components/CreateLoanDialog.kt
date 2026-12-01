package com.kshetrakredit.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.ui.theme.PrimaryYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateLoanDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (amount: Double, purpose: String, term: Int, category: String, collateral: String, rate: Double) -> Unit
) {
    var amountText by remember { mutableStateOf("25000") }
    var purposeText by remember { mutableStateOf("") }
    var termText by remember { mutableStateOf("6") }
    val categories = listOf("Agriculture", "Small Business", "Education", "Healthcare", "Personal")
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var collateralText by remember { mutableStateOf("Agricultural Land Documents") }
    var interestRate by remember { mutableStateOf(7.5) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isHindi) "नया ऋण अनुरोध बनाएं" else "Create Loan Request",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { c -> c.isDigit() }
                        errorMessage = null
                    },
                    label = { Text(if (isHindi) "ऋण राशि (₹)" else "Loan Amount (₹)") },
                    placeholder = { Text("₹2,000 - ₹1,00,000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = purposeText,
                    onValueChange = {
                        purposeText = it
                        errorMessage = null
                    },
                    label = { Text(if (isHindi) "ऋण का उद्देश्य" else "Purpose of Loan") },
                    placeholder = { Text("Min 10 chars (e.g. Purchase irrigation equipment)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isHindi) "श्रेणी" else "Category",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryYellow,
                                selectedLabelColor = Color(0xFF1E2022)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = collateralText,
                    onValueChange = { collateralText = it },
                    label = { Text(if (isHindi) "जमानत / कोलेटरल विवरण" else "Collateral / Security Details") },
                    placeholder = { Text("e.g. Land papers, Tractor RC, None") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = termText,
                    onValueChange = {
                        termText = it.filter { c -> c.isDigit() }
                        errorMessage = null
                    },
                    label = { Text(if (isHindi) "चुकौती अवधि (महीने)" else "Repayment Term (Months)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Interest Rate: ${String.format("%.1f", interestRate)}% p.a.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = interestRate.toFloat(),
                    onValueChange = { interestRate = it.toDouble() },
                    valueRange = 6.0f..10.0f,
                    steps = 7
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val term = termText.toIntOrNull() ?: 0
                    when {
                        amount < 2000 || amount > 100000 ->
                            errorMessage = if (isHindi) "राशि ₹2,000 - ₹1,00,000 होनी चाहिए" else "Amount must be ₹2,000 - ₹1,00,000"
                        purposeText.trim().length < 10 ->
                            errorMessage = if (isHindi) "उद्देश्य कम से कम 10 अक्षरों का लिखें" else "Purpose must be at least 10 characters"
                        term < 1 || term > 24 ->
                            errorMessage = if (isHindi) "अवधि 1 - 24 महीने होनी चाहिए" else "Term must be 1 - 24 months"
                        else -> {
                            onSubmit(amount, purposeText.trim(), term, selectedCategory, collateralText, interestRate)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow, contentColor = Color(0xFF1E2022))
            ) {
                Text(if (isHindi) "सबमिट करें" else "Submit Request", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "रद्द करें" else "Cancel")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
