package com.kshetrakredit.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.kshetrakredit.app.ui.components.TrustScoreBadge
import com.kshetrakredit.app.ui.theme.TrustHigh
import com.kshetrakredit.app.ui.viewmodel.MainViewModel

@Composable
fun LenderDashboardScreen(viewModel: MainViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val investments by viewModel.lenderInvestments.collectAsState()
    val summary by viewModel.lenderSummary.collectAsState()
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
                        Column {
                            Text(
                                text = user?.name ?: "Lender Portfolio",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "P2P Community Investor",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                        user?.let { TrustScoreBadge(score = it.trustScore) }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatItem(
                            title = if (isHindi) "कुल निवेश" else "Total Invested",
                            value = "₹${String.format("%,.0f", summary?.totalInvested ?: 0.0)}"
                        )
                        StatItem(
                            title = if (isHindi) "अनुमानित कमाई" else "Est. Returns",
                            value = "₹${String.format("%,.0f", summary?.estimatedReturns ?: 0.0)}",
                            color = TrustHigh
                        )
                        StatItem(
                            title = if (isHindi) "सक्रिय निवेश" else "Active",
                            value = "${summary?.activeCount ?: 0}"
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
                                text = if (isHindi) "कुल प्लेटफ़ॉर्म फंड" else "Platform Funded",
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
                                text = if (isHindi) "औसत ब्याज" else "Avg Return",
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
                                text = if (isHindi) "उधारकर्ता" else "Borrowers",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "${stats.totalBorrowers}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        item {
            Text(
                text = if (isHindi) "मेरे सक्रिय निवेश" else "My Investment History",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (investments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isHindi) "आपने अभी तक कोई लोन फंड नहीं किया है" else "No investments funded yet. Explore Marketplace!",
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(investments, key = { it.id }) { item ->
                val repayments = item.loanRequest.repayments.orEmpty()
                val paidCount = repayments.count { it.status == "PAID" }
                val expectedReturn = item.amount * (item.loanRequest.interestRate / 100.0) * (item.loanRequest.repaymentTerm / 12.0)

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
                                text = "Funded: ₹${String.format("%,.0f", item.amount)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${item.loanRequest.interestRate}% p.a. • ${item.loanRequest.status}",
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFD95F02),
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Borrower: ${item.loanRequest.borrower?.name ?: "Verified Borrower"} (${item.loanRequest.category})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = item.loanRequest.purpose,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Est. Return: +₹${String.format("%,.0f", expectedReturn)}",
                                fontSize = 12.sp,
                                color = TrustHigh,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (repayments.isNotEmpty()) {
                                Text(
                                    text = "Repayment: $paidCount/${repayments.size} EMIs",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(title: String, value: String, color: Color = Color.Unspecified) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.onSurface
        )
        Text(text = title, fontSize = 12.sp, color = Color.Gray)
    }
}
