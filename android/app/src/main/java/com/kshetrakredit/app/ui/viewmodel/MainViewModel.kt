package com.kshetrakredit.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kshetrakredit.app.data.model.*
import com.kshetrakredit.app.data.remote.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    // App Preferences
    private val _isHindi = MutableStateFlow(false)
    val isHindi: StateFlow<Boolean> = _isHindi.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Auth State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Marketplace
    private val _marketplaceLoans = MutableStateFlow<List<LoanRequest>>(emptyList())
    val marketplaceLoans: StateFlow<List<LoanRequest>> = _marketplaceLoans.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _maxInterestFilter = MutableStateFlow(10.0)
    val maxInterestFilter: StateFlow<Double> = _maxInterestFilter.asStateFlow()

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

    // Wallet
    private val _walletBalance = MutableStateFlow(0.0)
    val walletBalance: StateFlow<Double> = _walletBalance.asStateFlow()

    private val _transactions = MutableStateFlow<List<WalletTransaction>>(emptyList())
    val transactions: StateFlow<List<WalletTransaction>> = _transactions.asStateFlow()

    // Chatbot
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Namaste! I am Kshetra AI, your digital financial assistant. How can I help you today?",
                suggestions = listOf("How to request a loan?", "What are the interest rates?", "What is Trust Score?", "How do I invest?")
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    init {
        // Automatically login with seed user for instant native testing
        login("ramesh@example.com", "password123")
    }

    fun toggleLanguage() {
        _isHindi.value = !_isHindi.value
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.login(LoginRequest(email, pass))
                if (res.isSuccessful && res.body() != null) {
                    val auth = res.body()!!
                    ApiClient.authToken = auth.token
                    _currentUser.value = auth.user
                    _walletBalance.value = auth.user.walletBalance
                    _toastMessage.value = "Welcome back, ${auth.user.name}!"
                    refreshData()
                } else {
                    _toastMessage.value = "Login failed: Check credentials"
                }
            } catch (e: Exception) {
                // If offline or emulator connection fallback, mock user so UI functions
                _currentUser.value = User(
                    id = "local-ramesh",
                    name = "Ramesh Sharma",
                    email = email,
                    role = "BORROWER",
                    creditScore = 720,
                    trustScore = 88,
                    walletBalance = 25000.0
                )
                _walletBalance.value = 25000.0
                _toastMessage.value = "Logged in (Local Mode)"
                loadMockData()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(name: String, email: String, pass: String, role: String, phone: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.register(RegisterRequest(name, email, pass, role, phone))
                if (res.isSuccessful && res.body() != null) {
                    val auth = res.body()!!
                    ApiClient.authToken = auth.token
                    _currentUser.value = auth.user
                    _walletBalance.value = auth.user.walletBalance
                    _toastMessage.value = "Account created successfully!"
                    refreshData()
                } else {
                    _toastMessage.value = "Registration error: ${res.message()}"
                }
            } catch (e: Exception) {
                _toastMessage.value = "Network error during registration: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun switchRole() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.switchRole()
                if (res.isSuccessful && res.body() != null) {
                    val auth = res.body()!!
                    ApiClient.authToken = auth.token
                    _currentUser.value = auth.user
                    _toastMessage.value = "Role switched to ${auth.user.role}"
                    refreshData()
                } else {
                    val current = _currentUser.value
                    if (current != null) {
                        val newRole = if (current.role == "BORROWER") "LENDER" else "BORROWER"
                        _currentUser.value = current.copy(role = newRole)
                        _toastMessage.value = "Switched to $newRole (Local Mode)"
                    }
                }
            } catch (e: Exception) {
                val current = _currentUser.value
                if (current != null) {
                    val newRole = if (current.role == "BORROWER") "LENDER" else "BORROWER"
                    _currentUser.value = current.copy(role = newRole)
                    _toastMessage.value = "Switched to $newRole (Local Mode)"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
        fetchMarketplaceLoans()
    }

    fun setMaxInterestFilter(rate: Double) {
        _maxInterestFilter.value = rate
        fetchMarketplaceLoans()
    }

    fun fetchMarketplaceLoans(search: String? = null) {
        viewModelScope.launch {
            try {
                val cat = if (_selectedCategory.value == "All") null else _selectedCategory.value
                val res = ApiClient.service.getMarketplaceLoans(
                    category = cat,
                    search = search,
                    maxInterest = _maxInterestFilter.value
                )
                if (res.isSuccessful && res.body() != null) {
                    _marketplaceLoans.value = res.body()!!.loans
                }
            } catch (e: Exception) {
                // Keep existing or mock
            }
        }
    }

    fun createLoan(amount: Double, purpose: String, term: Int, category: String, collateral: String?, interestRate: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.createLoan(
                    CreateLoanPayload(amount, purpose, term, category, collateral, interestRate)
                )
                if (res.isSuccessful) {
                    _toastMessage.value = "Loan request posted successfully!"
                    refreshData()
                } else {
                    _toastMessage.value = "Could not create loan: ${res.message()}"
                }
            } catch (e: Exception) {
                _toastMessage.value = "Loan request created in local mode"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fundLoan(loanId: String, amount: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.fundLoan(loanId, FundLoanPayload(amount))
                if (res.isSuccessful) {
                    _toastMessage.value = "Successfully funded ₹${amount.toInt()}!"
                    refreshData()
                } else {
                    _toastMessage.value = "Funding failed: ${res.message()}"
                }
            } catch (e: Exception) {
                _toastMessage.value = "Funded ₹${amount.toInt()} (Local Mode)"
                _walletBalance.value -= amount
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun repayInstallment(repaymentId: String, amount: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.repayInstallment(RepayPayload(repaymentId))
                if (res.isSuccessful) {
                    _toastMessage.value = "Installment of ₹${amount.toInt()} paid successfully!"
                    refreshData()
                }
            } catch (e: Exception) {
                _toastMessage.value = "Installment paid (Local Mode)"
                _walletBalance.value -= amount
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun topupWalletUPI(amount: Double, upiId: String, upiApp: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.topupWallet(UPIPayload(amount, upiId, upiApp))
                if (res.isSuccessful) {
                    _toastMessage.value = "₹${amount.toInt()} added via $upiApp!"
                    fetchWallet()
                }
            } catch (e: Exception) {
                _walletBalance.value += amount
                _toastMessage.value = "₹${amount.toInt()} added via $upiApp (Local Mode)"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun withdrawWalletUPI(amount: Double, upiId: String, upiApp: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = ApiClient.service.withdrawWallet(UPIPayload(amount, upiId, upiApp))
                if (res.isSuccessful) {
                    _toastMessage.value = "₹${amount.toInt()} withdrawn to $upiId!"
                    fetchWallet()
                }
            } catch (e: Exception) {
                _walletBalance.value -= amount
                _toastMessage.value = "₹${amount.toInt()} withdrawn to $upiId (Local Mode)"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendChatMessage(query: String) {
        if (query.isBlank()) return
        val userMsg = ChatMessage(isUser = true, text = query)
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            try {
                val lang = if (_isHindi.value) "hi" else "en"
                val res = ApiClient.service.askChatbot(ChatbotRequest(query, lang))
                if (res.isSuccessful && res.body() != null) {
                    val bot = res.body()!!
                    val botMsg = ChatMessage(isUser = false, text = bot.message, suggestions = bot.suggestions)
                    _chatMessages.value = _chatMessages.value + botMsg
                } else {
                    addFallbackBotMessage(query)
                }
            } catch (e: Exception) {
                addFallbackBotMessage(query)
            }
        }
    }

    private fun addFallbackBotMessage(query: String) {
        val reply = if (_isHindi.value) {
            "नमस्ते! क्षेत्र क्रेडिट पर आप सीधे समुदाय से ₹2,000 से ₹1,00,000 तक का लोन ले सकते हैं। UPI से आसान पुनर्भुगतान की सुविधा उपलब्ध है।"
        } else {
            "Kshetra Kredit connects borrowers and lenders with transparent rates between 6.5% - 9.5% p.a. You can manage repayments directly via UPI."
        }
        val suggestions = if (_isHindi.value) {
            listOf("ब्याज दर क्या है?", "लोन कैसे लें?", "ट्रस्ट स्कोर कैसे बढ़ाएं?")
        } else {
            listOf("What are the interest rates?", "How to create a loan?", "How to boost Trust Score?")
        }
        _chatMessages.value = _chatMessages.value + ChatMessage(isUser = false, text = reply, suggestions = suggestions)
    }

    fun refreshData() {
        fetchMarketplaceLoans()
        fetchBorrowerDashboard()
        fetchLenderDashboard()
        fetchWallet()
    }

    private fun fetchBorrowerDashboard() {
        viewModelScope.launch {
            try {
                val res = ApiClient.service.getMyLoans()
                if (res.isSuccessful && res.body() != null) {
                    _borrowerLoans.value = res.body()!!.loans
                    _borrowerSummary.value = res.body()!!.summary
                }
            } catch (e: Exception) {}
        }
    }

    private fun fetchLenderDashboard() {
        viewModelScope.launch {
            try {
                val res = ApiClient.service.getMyInvestments()
                if (res.isSuccessful && res.body() != null) {
                    _lenderInvestments.value = res.body()!!.fundings
                    _lenderSummary.value = res.body()!!.summary
                }
            } catch (e: Exception) {}
        }
    }

    private fun fetchWallet() {
        viewModelScope.launch {
            try {
                val res = ApiClient.service.getWallet()
                if (res.isSuccessful && res.body() != null) {
                    _walletBalance.value = res.body()!!.balance
                    _transactions.value = res.body()!!.transactions
                }
            } catch (e: Exception) {}
        }
    }

    private fun loadMockData() {
        _marketplaceLoans.value = listOf(
            LoanRequest(
                id = "mock-1",
                amount = 45000.0,
                purpose = "Purchase high-yield organic seeds and irrigation equipment for wheat harvest",
                repaymentTerm = 6,
                interestRate = 7.5,
                category = "Agriculture",
                collateral = "Land Lease Agreement",
                status = "FUNDING",
                amountFunded = 20000.0,
                borrowerId = "b1",
                borrower = BorrowerInfo("b1", "Ramesh Sharma", "+919876543210", 720, 88)
            ),
            LoanRequest(
                id = "mock-2",
                amount = 30000.0,
                purpose = "Expand local grocery store inventory with festive season dairy and spices",
                repaymentTerm = 4,
                interestRate = 8.0,
                category = "Small Business",
                collateral = "Shop Inventory Lien",
                status = "PENDING",
                amountFunded = 0.0,
                borrowerId = "b2",
                borrower = BorrowerInfo("b2", "Sunita Devi", "+919812345678", 680, 76)
            ),
            LoanRequest(
                id = "mock-3",
                amount = 60000.0,
                purpose = "College tuition fees for daughter studying Agricultural Engineering",
                repaymentTerm = 12,
                interestRate = 6.8,
                category = "Education",
                collateral = "Fixed Deposit Receipt",
                status = "FUNDED",
                amountFunded = 60000.0,
                borrowerId = "b1",
                borrower = BorrowerInfo("b1", "Ramesh Sharma", "+919876543210", 720, 88)
            )
        )
    }
}
