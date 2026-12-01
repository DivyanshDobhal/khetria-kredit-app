package com.kshetrakredit.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.ui.components.CreditScoreBadge
import com.kshetrakredit.app.ui.components.TrustScoreBadge
import com.kshetrakredit.app.ui.theme.PrimaryYellow
import com.kshetrakredit.app.ui.theme.TrustHigh
import com.kshetrakredit.app.ui.viewmodel.MainViewModel

@Composable
fun BorrowerDashboardScreen(
    viewModel: MainViewModel,
    onCreateLoanClick: () -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val loans by viewModel.borrowerLoans.collectAsState()
    val summary by viewModel.borrowerSummary.collectAsState()
    val platformStats by viewModel.platformStats.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.name ?: "Borrower",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = user?.email ?: "",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            user?.let {
                                TrustScoreBadge(score = it.trustScore)
                                CreditScoreBadge(score = it.creditScore)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBox(
                            title = if (isHindi) "कुल उधार" else "Total Borrowed",
                            value = "₹${String.format("%,.0f", summary?.totalBorrowed ?: 0.0)}"
                        )
                        StatBox(
                            title = if (isHindi) "बकाया राशि" else "Outstanding",
                            value = "₹${String.format("%,.0f", summary?.outstandingBalance ?: 0.0)}"
                        )
                        StatBox(
                            title = if (isHindi) "सक्रिय / पूर्ण" else "Active / Done",
                            value = "${summary?.activeCount ?: 0} / ${summary?.completedCount ?: 0}"
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        platformStats?.let { stats ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isHindi) "समुदाय कुल फंड" else "Community Volume",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "₹${String.format("%,.0f", stats.totalVolumeFunded)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isHindi) "औसत ब्याज" else "Avg Interest",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "${stats.averageInterestRate}% p.a.",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isHindi) "कुल ऋण" else "Total Loans",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "${stats.totalLoans}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        item {
            Button(
                onClick = onCreateLoanClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryYellow,
                    contentColor = Color(0xFF1E2022)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "नया लोन अनुरोध जोड़ें" else "Create New Loan Request",
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        item {
            Text(
                text = if (isHindi) "मेरे सक्रिय लोन और किश्तें" else "My Loans & Repayment Schedule",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (loans.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isHindi) "आपका कोई सक्रिय लोन नहीं है" else "No loans taken yet",
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(loans, key = { it.id }) { loan ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "₹${String.format("%,.0f", loan.amount)} • ${loan.category}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Surface(
                                color = if (loan.status == "FUNDED" || loan.status == "REPAID") Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = loan.status,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (loan.status == "FUNDED" || loan.status == "REPAID") TrustHigh else Color(0xFFD95F02)
                                )
                            }
                        }
                        Text(text = loan.purpose, fontSize = 13.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Funded: ₹${String.format("%,.0f", loan.amountFunded)} / ₹${String.format("%,.0f", loan.amount)} • ${loan.interestRate}% p.a.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        loan.repayments?.let { repayments ->
                            if (repayments.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isHindi) "किश्त अनुसूची:" else "Repayment Schedule:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                repayments.forEach { rep ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "EMI #${rep.installmentNo}: ₹${String.format("%,.0f", rep.amount)}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "Due: ${rep.dueDate.take(10)}",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        if (rep.status != "PAID") {
                                            FilledTonalButton(
                                                onClick = { viewModel.repayInstallment(rep.id, rep.amount) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isHindi) "भुगतान करें" else "Pay EMI", fontSize = 11.sp)
                                            }
                                        } else {
                                            Text("Paid ✓", color = TrustHigh, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = title, fontSize = 11.sp, color = Color.Gray)
    }
}
