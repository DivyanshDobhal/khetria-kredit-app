package com.kshetrakredit.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.data.model.LoanRequest
import com.kshetrakredit.app.ui.components.FundLoanDialog
import com.kshetrakredit.app.ui.components.LoanCard
import com.kshetrakredit.app.ui.theme.PrimaryYellow
import com.kshetrakredit.app.ui.viewmodel.MainViewModel

@Composable
fun MarketplaceScreen(
    viewModel: MainViewModel,
    onSpeak: (String) -> Unit,
    onCreateLoanClick: () -> Unit
) {
    val loans by viewModel.marketplaceLoans.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val maxInterest by viewModel.maxInterestFilter.collectAsState()
    val walletBalance by viewModel.walletBalance.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedLoanToFund by remember { mutableStateOf<LoanRequest?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val categories = listOf("All", "Agriculture", "Small Business", "Education", "Healthcare", "Personal")
    val isLender = currentUser?.role == "LENDER"

    Scaffold(
        floatingActionButton = {
            if (!isLender) {
                ExtendedFloatingActionButton(
                    onClick = onCreateLoanClick,
                    containerColor = PrimaryYellow,
                    contentColor = Color(0xFF1E2022),
                    icon = { Icon(Icons.Default.Add, contentDescription = "Create Loan") },
                    text = { Text(if (isHindi) "लोन अनुरोध करें" else "Request Loan", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Search Bar & Filter Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.fetchMarketplaceLoans(it)
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(if (isHindi) "लोन या उद्देश्य खोजें..." else "Search loans or purpose...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { showFilterSheet = !showFilterSheet },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filters",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Category Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setCategoryFilter(cat) },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryYellow,
                            selectedLabelColor = Color(0xFF1E2022)
                        )
                    )
                }
            }

            // Interest Rate Filter Slider
            if (showFilterSheet) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Max Interest Rate:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("${String.format("%.1f", maxInterest)}% p.a.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = maxInterest.toFloat(),
                            onValueChange = { viewModel.setMaxInterestFilter(it.toDouble()) },
                            valueRange = 6.0f..12.0f,
                            steps = 11
                        )
                    }
                }
            }

            // Loans list
            if (loans.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isHindi) "कोई सक्रिय लोन नहीं मिला" else "No active loans found",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isHindi) "नया लोन अनुरोध करने के लिए नीचे बटन दबाएं" else "Try clearing filters or request a new loan",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(loans, key = { it.id }) { loan ->
                        LoanCard(
                            loan = loan,
                            isLender = isLender,
                            isHindi = isHindi,
                            onSpeak = onSpeak,
                            onFundClick = { selectedLoanToFund = loan }
                        )
                    }
                }
            }
        }
    }

    // Fund Loan Dialog
    selectedLoanToFund?.let { loan ->
        FundLoanDialog(
            loan = loan,
            walletBalance = walletBalance,
            onDismiss = { selectedLoanToFund = null },
            onConfirmFund = { amount ->
                viewModel.fundLoan(loan.id, amount)
                selectedLoanToFund = null
            }
        )
    }
}
