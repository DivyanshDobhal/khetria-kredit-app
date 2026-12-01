package com.kshetrakredit.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kshetrakredit.app.data.local.SessionManager
import com.kshetrakredit.app.data.model.*
import com.kshetrakredit.app.data.remote.NetworkMonitor
import com.kshetrakredit.app.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    data object Checking : AuthState()
    data object Unauthenticated : AuthState()
    data class Authenticated(val user: User) : AuthState()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val loanRepository: LoanRepository,
    private val dashboardRepository: DashboardRepository,
    private val walletRepository: WalletRepository,
    private val notificationRepository: NotificationRepository,
    private val chatbotRepository: ChatbotRepository,
    private val sessionManager: SessionManager,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    // App Preferences (persisted)
    private val _isHindi = MutableStateFlow(sessionManager.isHindi())
    val isHindi: StateFlow<Boolean> = _isHindi.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(sessionManager.isDarkTheme())
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Connectivity & Cache State
    val isDeviceConnected: StateFlow<Boolean> = networkMonitor.isConnected
    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    // Auth State
    private val _authState = MutableStateFlow<AuthState>(AuthState.Checking)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _screenError = MutableStateFlow<String?>(null)
    val screenError: StateFlow<String?> = _screenError.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Marketplace
    private val _marketplaceLoans = MutableStateFlow<List<LoanRequest>>(emptyList())
    val marketplaceLoans: StateFlow<List<LoanRequest>> = _marketplaceLoans.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _maxInterestFilter = MutableStateFlow(12.0)
    val maxInterestFilter: StateFlow<Double> = _maxInterestFilter.asStateFlow()

    private val _maxAmountFilter = MutableStateFlow(100000.0)
    val maxAmountFilter: StateFlow<Double> = _maxAmountFilter.asStateFlow()

    private val _maxTermFilter = MutableStateFlow(24)
    val maxTermFilter: StateFlow<Int> = _maxTermFilter.asStateFlow()

    private var currentSearchQuery: String? = null

    private val _selectedLoanDetail = MutableStateFlow<LoanRequest?>(null)
    val selectedLoanDetail: StateFlow<LoanRequest?> = _selectedLoanDetail.asStateFlow()

    // Borrower Dashboard
    private val _borrowerLoans = MutableStateFlow<List<LoanRequest>>(emptyList())
    val borrowerLoans: StateFlow<List<LoanRequest>> = _borrowerLoans.asStateFlow()

    private val _borrowerSummary = MutableStateFlow<BorrowerSummary?>(null)
    val borrowerSummary: StateFlow<BorrowerSummary?> = _borrowerSummary.asStateFlow()

    // Lender Dashboard
    private val _lenderInvestments = MutableStateFlow<List<InvestmentItem>>(emptyList())
    val lenderInvestments: StateFlow<List<InvestmentItem>> = _lenderInvestments.asStateFlow()

    private val _lenderSummary = MutableStateFlow<LenderSummary?>(null)
    val lenderSummary: StateFlow<LenderSummary?> = _lenderSummary.asStateFlow()

    // Platform Analytics
    private val _platformStats = MutableStateFlow<PlatformStats?>(null)
    val platformStats: StateFlow<PlatformStats?> = _platformStats.asStateFlow()

    // Wallet
    private val _walletBalance = MutableStateFlow(0.0)
    val walletBalance: StateFlow<Double> = _walletBalance.asStateFlow()

    private val _transactions = MutableStateFlow<List<WalletTransaction>>(emptyList())
    val transactions: StateFlow<List<WalletTransaction>> = _transactions.asStateFlow()

    // Notifications
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _unreadNotificationCount = MutableStateFlow(0)
    val unreadNotificationCount: StateFlow<Int> = _unreadNotificationCount.asStateFlow()

    // Chatbot
    private val _chatMessages = MutableStateFlow(initialChatMessages(_isHindi.value))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    init {
        observeUnauthorizedEvents()
        restoreSession()
    }

    private fun observeUnauthorizedEvents() {
        viewModelScope.launch {
            sessionManager.unauthorizedEvents.collect {
                _currentUser.value = null
                _authState.value = AuthState.Unauthenticated
                _authError.value = if (_isHindi.value) {
                    "सत्र समाप्त हो गया है। कृपया पुनः लॉगिन करें।"
                } else {
                    "Session expired. Please log in again."
                }
            }
        }
    }

    fun restoreSession() {
        viewModelScope.launch {
            if (!authRepository.hasStoredToken()) {
                _authState.value = AuthState.Unauthenticated
                return@launch
            }

            _authState.value = AuthState.Checking
            when (val result = authRepository.restoreSession()) {
                is RepoResult.Success -> {
                    _currentUser.value = result.data
                    _walletBalance.value = result.data.walletBalance
                    _isOfflineMode.value = result.isFromCache
                    _authState.value = AuthState.Authenticated(result.data)
                    refreshData()
                }
                is RepoResult.Error -> {
                    _currentUser.value = null
                    _authState.value = AuthState.Unauthenticated
                    if (!result.isUnauthorized) {
                        _authError.value = result.message
                    }
                }
            }
        }
    }

    fun toggleLanguage() {
        val next = !_isHindi.value
        _isHindi.value = next
        sessionManager.setHindi(next)
        if (_chatMessages.value.size == 1 && !_chatMessages.value[0].isUser) {
            _chatMessages.value = initialChatMessages(next)
        }
    }

    fun toggleTheme() {
        val next = !_isDarkTheme.value
        _isDarkTheme.value = next
        sessionManager.setDarkTheme(next)
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearScreenError() {
        _screenError.value = null
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            when (val result = authRepository.login(email, pass)) {
                is RepoResult.Success -> {
                    val user = result.data.user
                    _currentUser.value = user
                    _walletBalance.value = user.walletBalance
                    _isOfflineMode.value = false
                    _authState.value = AuthState.Authenticated(user)
                    _toastMessage.value = if (_isHindi.value) {
                        "स्वागत है, ${user.name}!"
                    } else {
                        "Welcome back, ${user.name}!"
                    }
                    refreshData()
                }
                is RepoResult.Error -> {
                    _authError.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun register(name: String, email: String, pass: String, role: String, phone: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            when (val result = authRepository.register(name, email, pass, role, phone)) {
                is RepoResult.Success -> {
                    val user = result.data.user
                    _currentUser.value = user
                    _walletBalance.value = user.walletBalance
                    _isOfflineMode.value = false
                    _authState.value = AuthState.Authenticated(user)
                    _toastMessage.value = if (_isHindi.value) {
                        "खाता सफलतापूर्वक बनाया गया!"
                    } else {
                        "Account created successfully!"
                    }
                    refreshData()
                }
                is RepoResult.Error -> {
                    _authError.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.logout()
            _currentUser.value = null
            _marketplaceLoans.value = emptyList()
            _borrowerLoans.value = emptyList()
            _borrowerSummary.value = null
            _lenderInvestments.value = emptyList()
            _lenderSummary.value = null
            _platformStats.value = null
            _walletBalance.value = 0.0
            _transactions.value = emptyList()
            _notifications.value = emptyList()
            _unreadNotificationCount.value = 0
            _selectedLoanDetail.value = null
            _screenError.value = null
            _authState.value = AuthState.Unauthenticated
            _isLoading.value = false
        }
    }

    fun switchRole() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = authRepository.switchRole()) {
                is RepoResult.Success -> {
                    val user = result.data.user
                    _currentUser.value = user
                    _authState.value = AuthState.Authenticated(user)
                    _toastMessage.value = "Role switched to ${user.role}"
                    refreshData()
                }
                is RepoResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
        fetchMarketplaceLoans(currentSearchQuery)
    }

    fun setMaxInterestFilter(rate: Double) {
        _maxInterestFilter.value = rate
        fetchMarketplaceLoans(currentSearchQuery)
    }

    fun setMaxAmountFilter(amount: Double) {
        _maxAmountFilter.value = amount
        fetchMarketplaceLoans(currentSearchQuery)
    }

    fun setMaxTermFilter(months: Int) {
        _maxTermFilter.value = months
        fetchMarketplaceLoans(currentSearchQuery)
    }

    fun resetFilters() {
        _selectedCategory.value = "All"
        _maxInterestFilter.value = 12.0
        _maxAmountFilter.value = 100000.0
        _maxTermFilter.value = 24
        currentSearchQuery = null
        fetchMarketplaceLoans(null)
    }

    fun fetchMarketplaceLoans(search: String? = currentSearchQuery) {
        currentSearchQuery = search
        viewModelScope.launch {
            val cat = if (_selectedCategory.value == "All") null else _selectedCategory.value
            val maxInt = if (_maxInterestFilter.value < 12.0) _maxInterestFilter.value else null
            val maxAmt = if (_maxAmountFilter.value < 100000.0) _maxAmountFilter.value else null
            val maxTrm = if (_maxTermFilter.value < 24) _maxTermFilter.value else null

            when (val result = loanRepository.getMarketplaceLoans(cat, search, maxInt, maxAmt, maxTrm)) {
                is RepoResult.Success -> {
                    _marketplaceLoans.value = result.data
                    if (result.isFromCache) _isOfflineMode.value = true
                    else _isOfflineMode.value = false
                    _screenError.value = null
                }
                is RepoResult.Error -> {
                    if (result.isNetworkError) _isOfflineMode.value = true
                    _screenError.value = result.message
                }
            }
        }
    }

    fun fetchLoanDetail(loanId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = loanRepository.getLoanById(loanId)) {
                is RepoResult.Success -> {
                    _selectedLoanDetail.value = result.data
                    if (result.isFromCache) _isOfflineMode.value = true
                }
                is RepoResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun clearLoanDetail() {
        _selectedLoanDetail.value = null
    }

    fun createLoan(
        amount: Double,
        purpose: String,
        term: Int,
        category: String,
        collateral: String?,
        interestRate: Double
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = loanRepository.createLoan(amount, purpose, term, category, collateral, interestRate)) {
                is RepoResult.Success -> {
                    _toastMessage.value = if (_isHindi.value) {
                        "ऋण अनुरोध सफलतापूर्वक सबमिट किया गया!"
                    } else {
                        "Loan request posted successfully!"
                    }
                    refreshData()
                }
                is RepoResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun fundLoan(loanId: String, amount: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = loanRepository.fundLoan(loanId, amount)) {
                is RepoResult.Success -> {
                    _toastMessage.value = "Successfully funded ₹${amount.toInt()}!"
                    _selectedLoanDetail.value = null
                    refreshData()
                }
                is RepoResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun repayInstallment(repaymentId: String, amount: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = loanRepository.repayInstallment(repaymentId)) {
                is RepoResult.Success -> {
                    _toastMessage.value = "Installment of ₹${amount.toInt()} paid successfully!"
                    refreshData()
                }
                is RepoResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun topupWalletUPI(amount: Double, upiId: String, upiApp: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = walletRepository.topup(amount, upiId, upiApp)) {
                is RepoResult.Success -> {
                    _walletBalance.value = result.data.newBalance
                    _toastMessage.value = "₹${amount.toInt()} added via $upiApp!"
                    refreshData()
                }
                is RepoResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun withdrawWalletUPI(amount: Double, upiId: String, upiApp: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = walletRepository.withdraw(amount, upiId, upiApp)) {
                is RepoResult.Success -> {
                    _walletBalance.value = result.data.newBalance
                    _toastMessage.value = "₹${amount.toInt()} withdrawn to $upiId!"
                    refreshData()
                }
                is RepoResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun markNotificationRead(notificationId: String) {
        val userId = _currentUser.value?.id ?: return
        viewModelScope.launch {
            when (val result = notificationRepository.markRead(notificationId)) {
                is RepoResult.Success -> fetchNotifications(userId)
                is RepoResult.Error -> _toastMessage.value = result.message
            }
        }
    }

    fun markAllNotificationsRead() {
        val userId = _currentUser.value?.id ?: return
        viewModelScope.launch {
            when (val result = notificationRepository.markAllRead(userId)) {
                is RepoResult.Success -> fetchNotifications(userId)
                is RepoResult.Error -> _toastMessage.value = result.message
            }
        }
    }

    fun sendChatMessage(query: String) {
        if (query.isBlank()) return
        val userMsg = ChatMessage(isUser = true, text = query.trim())
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _isChatSending.value = true
            val lang = if (_isHindi.value) "hi" else "en"
            when (val result = chatbotRepository.ask(query, lang)) {
                is RepoResult.Success -> {
                    val bot = result.data
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        isUser = false,
                        text = bot.message,
                        suggestions = bot.suggestions
                    )
                }
                is RepoResult.Error -> {
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        isUser = false,
                        text = result.message
                    )
                }
            }
            _isChatSending.value = false
        }
    }

    fun refreshData() {
        val user = _currentUser.value ?: return
        _screenError.value = null
        fetchCurrentUserProfile()
        fetchMarketplaceLoans(currentSearchQuery)
        fetchPlatformStats()
        fetchWallet(user.id)
        fetchNotifications(user.id)
        if (user.role == "LENDER") {
            fetchLenderDashboard(user.id)
        } else {
            fetchBorrowerDashboard(user.id)
        }
    }

    private fun fetchCurrentUserProfile() {
        viewModelScope.launch {
            when (val res = authRepository.restoreSession()) {
                is RepoResult.Success -> {
                    _currentUser.value = res.data
                    _authState.value = AuthState.Authenticated(res.data)
                    if (!res.isFromCache) {
                        _isOfflineMode.value = false
                    }
                }
                is RepoResult.Error -> {
                    if (res.isNetworkError) _isOfflineMode.value = true
                }
            }
        }
    }

    private fun fetchBorrowerDashboard(userId: String) {
        viewModelScope.launch {
            when (val res = dashboardRepository.getMyLoans(userId)) {
                is RepoResult.Success -> {
                    _borrowerLoans.value = res.data.loans
                    _borrowerSummary.value = res.data.summary
                    if (res.isFromCache) _isOfflineMode.value = true
                }
                is RepoResult.Error -> {
                    if (res.isNetworkError) _isOfflineMode.value = true
                }
            }
        }
    }

    private fun fetchLenderDashboard(userId: String) {
        viewModelScope.launch {
            when (val res = dashboardRepository.getMyInvestments(userId)) {
                is RepoResult.Success -> {
                    _lenderInvestments.value = res.data.fundings
                    _lenderSummary.value = res.data.summary
                    if (res.isFromCache) _isOfflineMode.value = true
                }
                is RepoResult.Error -> {
                    if (res.isNetworkError) _isOfflineMode.value = true
                }
            }
        }
    }

    private fun fetchPlatformStats() {
        viewModelScope.launch {
            when (val res = dashboardRepository.getPlatformStats()) {
                is RepoResult.Success -> _platformStats.value = res.data
                is RepoResult.Error -> {}
            }
        }
    }

    private fun fetchWallet(userId: String) {
        viewModelScope.launch {
            when (val res = walletRepository.getWallet(userId)) {
                is RepoResult.Success -> {
                    _walletBalance.value = res.data.balance
                    _transactions.value = res.data.transactions
                    if (res.isFromCache) _isOfflineMode.value = true
                }
                is RepoResult.Error -> {
                    if (res.isNetworkError) _isOfflineMode.value = true
                }
            }
        }
    }

    private fun fetchNotifications(userId: String) {
        viewModelScope.launch {
            when (val res = notificationRepository.getNotifications(userId)) {
                is RepoResult.Success -> {
                    _notifications.value = res.data.notifications
                    _unreadNotificationCount.value = res.data.unreadCount
                }
                is RepoResult.Error -> {}
            }
        }
    }

    private fun initialChatMessages(hindi: Boolean): List<ChatMessage> {
        return if (hindi) {
            listOf(
                ChatMessage(
                    isUser = false,
                    text = "नमस्ते! मैं क्षेत्र AI हूँ, आपका डिजिटल वित्तीय सहायक। आज मैं आपकी कैसे मदद कर सकता हूँ?",
                    suggestions = listOf(
                        "लोन के लिए आवेदन कैसे करें?",
                        "ब्याज दर क्या है?",
                        "ट्रस्ट स्कोर क्या है?",
                        "निवेश कैसे करें?"
                    )
                )
            )
        } else {
            listOf(
                ChatMessage(
                    isUser = false,
                    text = "Namaste! I am Kshetra AI, your digital financial assistant. How can I help you today?",
                    suggestions = listOf(
                        "How to request a loan?",
                        "What are the interest rates?",
                        "What is Trust Score?",
                        "How do I invest?"
                    )
                )
            )
        }
    }
}
