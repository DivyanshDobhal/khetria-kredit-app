package com.kshetrakredit.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.ui.components.UPIBottomSheet
import com.kshetrakredit.app.ui.theme.PrimaryYellow
import com.kshetrakredit.app.ui.theme.SecondaryOrange
import com.kshetrakredit.app.ui.theme.TrustHigh
import com.kshetrakredit.app.ui.viewmodel.MainViewModel

@Composable
fun WalletScreen(viewModel: MainViewModel) {
    val balance by viewModel.walletBalance.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()
    val isOffline by viewModel.isOfflineMode.collectAsState()
    val isConnected by viewModel.isDeviceConnected.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val canTransact = isConnected && !isOffline

    var showUpiSheet by remember { mutableStateOf(false) }
    var isDeposit by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PrimaryYellow, SecondaryOrange)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "क्षेत्र डिजिटल वॉलेट" else "Kshetra Digital Wallet",
                                color = Color(0xFF1E2022),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            IconButton(
                                onClick = { viewModel.refreshData() },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh Wallet",
                                    tint = Color(0xFF1E2022)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "₹${String.format("%,.2f", balance)}",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isHindi) "उपलब्ध बैलेंस" else "Available Balance",
                            color = Color(0xFFFFF9E6),
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    isDeposit = true
                                    showUpiSheet = true
                                },
                                enabled = canTransact && !isLoading,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF1E2022)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isHindi) "पैसे जोड़ें" else "Add Money", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    isDeposit = false
                                    showUpiSheet = true
                                },
                                enabled = canTransact && !isLoading,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isHindi) "निकासी" else "Withdraw", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (!canTransact) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isHindi) {
                                    "वॉलेट लेनदेन के लिए इंटरनेट और सर्वर कनेक्शन आवश्यक है"
                                } else {
                                    "Online server connection required for wallet transactions"
                                },
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Text(
                text = if (isHindi) "हाल के लेनदेन (UPI)" else "Recent Transactions (UPI)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isHindi) "कोई पिछला लेनदेन नहीं मिला" else "No transactions yet",
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.description,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${tx.upiApp ?: "UPI"} • ${tx.status}${tx.createdAt?.let { " • ${it.take(10)}" } ?: ""}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Text(
                            text = "${if (tx.type == "credit") "+" else "-"}₹${String.format("%,.0f", tx.amount)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (tx.type == "credit") TrustHigh else Color(0xFFE53935)
                        )
                    }
                }
            }
        }
    }

    if (showUpiSheet) {
        UPIBottomSheet(
            isDeposit = isDeposit,
            onDismiss = { showUpiSheet = false },
            onSubmit = { amount, upiId, upiApp ->
                if (isDeposit) {
                    viewModel.topupWalletUPI(amount, upiId, upiApp)
                } else {
                    viewModel.withdrawWalletUPI(amount, upiId, upiApp)
                }
                showUpiSheet = false
            }
        )
    }
}
