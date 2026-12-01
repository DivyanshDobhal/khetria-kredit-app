package com.kshetrakredit.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.ui.components.AudioTtsHelper
import com.kshetrakredit.app.ui.components.CreateLoanDialog
import com.kshetrakredit.app.ui.components.NotificationsSheet
import com.kshetrakredit.app.ui.screens.*
import com.kshetrakredit.app.ui.theme.KshetraKreditTheme
import com.kshetrakredit.app.ui.theme.PrimaryYellow
import com.kshetrakredit.app.ui.viewmodel.AuthState
import com.kshetrakredit.app.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

enum class NavScreen(val titleEn: String, val titleHi: String) {
    MARKETPLACE("Marketplace", "मार्केटप्लेस"),
    DASHBOARD("Dashboard", "डैशबोर्ड"),
    WALLET("Wallet", "वॉलेट"),
    CHATBOT("Kshetra AI", "क्षेत्र AI")
}

@AndroidEntryPoint
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private lateinit var ttsHelper: AudioTtsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ttsHelper = AudioTtsHelper(this)

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            val isHindi by viewModel.isHindi.collectAsState()
            val authState by viewModel.authState.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val authError by viewModel.authError.collectAsState()
            val toastMessage by viewModel.toastMessage.collectAsState()
            val isOfflineMode by viewModel.isOfflineMode.collectAsState()
            val isConnected by viewModel.isDeviceConnected.collectAsState()
            val notifications by viewModel.notifications.collectAsState()
            val unreadCount by viewModel.unreadNotificationCount.collectAsState()

            LaunchedEffect(toastMessage) {
                toastMessage?.let {
                    Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                    viewModel.clearToast()
                }
            }

            KshetraKreditTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (val state = authState) {
                        is AuthState.Checking -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = PrimaryYellow)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = if (isHindi) "क्षेत्र क्रेडिट लोड हो रहा है..." else "Connecting to Kshetra Kredit...",
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        is AuthState.Unauthenticated -> {
                            AuthScreen(
                                isHindi = isHindi,
                                isDarkTheme = isDarkTheme,
                                isLoading = isLoading,
                                authError = authError,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onToggleTheme = { viewModel.toggleTheme() },
                                onClearError = { viewModel.clearAuthError() },
                                onLogin = { email, pass -> viewModel.login(email, pass) },
                                onRegister = { name, email, pass, role, phone ->
                                    viewModel.register(name, email, pass, role, phone)
                                }
                            )
                        }

                        is AuthState.Authenticated -> {
                            val currentUser = state.user
                            var currentScreen by remember { mutableStateOf(NavScreen.MARKETPLACE) }
                            var showCreateLoanDialog by remember { mutableStateOf(false) }
                            var showNotificationsSheet by remember { mutableStateOf(false) }

                            Scaffold(
                                topBar = {
                                    TopAppBar(
                                        title = {
                                            Column {
                                                Text(
                                                    text = if (isHindi) "क्षेत्र क्रेडिट" else "Kshetra Kredit",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 18.sp
                                                )
                                                Text(
                                                    text = "${currentUser.role} • ${currentUser.name}",
                                                    fontSize = 11.sp,
                                                    color = Color.DarkGray
                                                )
                                            }
                                        },
                                        actions = {
                                            TextButton(onClick = { viewModel.switchRole() }) {
                                                Text(
                                                    text = if (currentUser.role == "BORROWER") "➔ Lender" else "➔ Borrower",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1E2022)
                                                )
                                            }

                                            IconButton(onClick = { showNotificationsSheet = true }) {
                                                BadgedBox(
                                                    badge = {
                                                        if (unreadCount > 0) {
                                                            Badge { Text(unreadCount.toString()) }
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Notifications,
                                                        contentDescription = "Notifications",
                                                        tint = Color(0xFF1E2022)
                                                    )
                                                }
                                            }

                                            TextButton(onClick = { viewModel.toggleLanguage() }) {
                                                Text(
                                                    text = if (isHindi) "EN" else "हिंदी",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1E2022)
                                                )
                                            }

                                            IconButton(onClick = { viewModel.toggleTheme() }) {
                                                Icon(
                                                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                    contentDescription = "Theme",
                                                    tint = Color(0xFF1E2022)
                                                )
                                            }

                                            IconButton(onClick = { viewModel.logout() }) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                                    contentDescription = "Logout",
                                                    tint = Color(0xFF1E2022)
                                                )
                                            }
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = PrimaryYellow,
                                            titleContentColor = Color(0xFF1E2022)
                                        )
                                    )
                                },
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        NavigationBarItem(
                                            selected = currentScreen == NavScreen.MARKETPLACE,
                                            onClick = { currentScreen = NavScreen.MARKETPLACE },
                                            icon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                                            label = { Text(if (isHindi) NavScreen.MARKETPLACE.titleHi else NavScreen.MARKETPLACE.titleEn) }
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == NavScreen.DASHBOARD,
                                            onClick = { currentScreen = NavScreen.DASHBOARD },
                                            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                                            label = { Text(if (isHindi) NavScreen.DASHBOARD.titleHi else NavScreen.DASHBOARD.titleEn) }
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == NavScreen.WALLET,
                                            onClick = { currentScreen = NavScreen.WALLET },
                                            icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                                            label = { Text(if (isHindi) NavScreen.WALLET.titleHi else NavScreen.WALLET.titleEn) }
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == NavScreen.CHATBOT,
                                            onClick = { currentScreen = NavScreen.CHATBOT },
                                            icon = { Icon(Icons.Default.SmartToy, contentDescription = null) },
                                            label = { Text(if (isHindi) NavScreen.CHATBOT.titleHi else NavScreen.CHATBOT.titleEn) }
                                        )
                                    }
                                }
                            ) { paddingValues ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(paddingValues)
                                ) {
                                    if (!isConnected || isOfflineMode) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFD95F02))
                                                .padding(horizontal = 16.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isHindi) {
                                                    "ऑफ़लाइन मोड • कैश्ड डेटा दिखाया जा रहा है"
                                                } else {
                                                    "Offline Mode • Showing cached data"
                                                },
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            TextButton(
                                                onClick = { viewModel.refreshData() },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                            ) {
                                                Text(
                                                    text = if (isHindi) "रीफ्रेश" else "Retry",
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f)) {
                                        when (currentScreen) {
                                            NavScreen.MARKETPLACE -> MarketplaceScreen(
                                                viewModel = viewModel,
                                                onSpeak = { text -> ttsHelper.speak(text, isHindi) },
                                                onCreateLoanClick = { showCreateLoanDialog = true }
                                            )
                                            NavScreen.DASHBOARD -> {
                                                if (currentUser.role == "LENDER") {
                                                    LenderDashboardScreen(viewModel = viewModel)
                                                } else {
                                                    BorrowerDashboardScreen(
                                                        viewModel = viewModel,
                                                        onCreateLoanClick = { showCreateLoanDialog = true }
                                                    )
                                                }
                                            }
                                            NavScreen.WALLET -> WalletScreen(viewModel = viewModel)
                                            NavScreen.CHATBOT -> ChatbotScreen(
                                                viewModel = viewModel,
                                                onSpeak = { text -> ttsHelper.speak(text, isHindi) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (showCreateLoanDialog) {
                                CreateLoanDialog(
                                    isHindi = isHindi,
                                    onDismiss = { showCreateLoanDialog = false },
                                    onSubmit = { amount, purpose, term, category, collateral, rate ->
                                        viewModel.createLoan(amount, purpose, term, category, collateral, rate)
                                        showCreateLoanDialog = false
                                    }
                                )
                            }

                            if (showNotificationsSheet) {
                                NotificationsSheet(
                                    notifications = notifications,
                                    isHindi = isHindi,
                                    onDismiss = { showNotificationsSheet = false },
                                    onMarkRead = { id -> viewModel.markNotificationRead(id) },
                                    onMarkAllRead = { viewModel.markAllNotificationsRead() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper.shutdown()
    }
}
