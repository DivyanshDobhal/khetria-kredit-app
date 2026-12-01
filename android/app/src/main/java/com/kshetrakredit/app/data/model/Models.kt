package com.kshetrakredit.app.data.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String? = null,
    val role: String, // "BORROWER" or "LENDER"
    val creditScore: Int = 650,
    val trustScore: Int = 70,
    val walletBalance: Double = 0.0
)

data class AuthResponse(
    val message: String,
    val token: String,
    val user: User
)

data class CurrentUserResponse(
    val user: User
)

data class LogoutResponse(
    val message: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String,
    val phone: String? = null
)

data class LoanRequest(
    val id: String,
    val amount: Double,
    val purpose: String,
    val repaymentTerm: Int,
    val interestRate: Double = 8.0,
    val category: String = "Personal",
    val collateral: String? = "None",
    val status: String = "PENDING", // PENDING, FUNDING, FUNDED, REPAID
    val amountFunded: Double = 0.0,
    val borrowerId: String,
    val borrower: BorrowerInfo? = null,
    val fundings: List<FundingInfo>? = null,
    val repayments: List<Repayment>? = null,
    val createdAt: String? = null
)

data class BorrowerInfo(
    val id: String,
    val name: String,
    val phone: String? = null,
    val creditScore: Int = 650,
    val trustScore: Int = 70
)

data class FundingInfo(
    val id: String,
    val amount: Double,
    val lender: LenderInfo? = null
)

data class LenderInfo(
    val id: String,
    val name: String
)

data class LoanDetailResponse(
    val loan: LoanRequest
)

data class CreateLoanPayload(
    val amount: Double,
    val purpose: String,
    val repaymentTerm: Int,
    val category: String,
    val collateral: String?,
    val interestRate: Double
)

data class CreateLoanResponse(
    val message: String,
    val loan: LoanRequest
)

data class FundLoanPayload(
    val amount: Double
)

data class RepayPayload(
    val repaymentId: String
)

data class LoansResponse(
    val loans: List<LoanRequest>
)

data class MyLoansResponse(
    val loans: List<LoanRequest>,
    val summary: BorrowerSummary
)

data class BorrowerSummary(
    val totalBorrowed: Double,
    val totalFunded: Double,
    val outstandingBalance: Double = 0.0,
    val activeCount: Int,
    val completedCount: Int,
    val pendingCount: Int
)

data class MyInvestmentsResponse(
    val fundings: List<InvestmentItem>,
    val summary: LenderSummary
)

data class InvestmentItem(
    val id: String,
    val amount: Double,
    val loanRequest: LoanRequest,
    val createdAt: String? = null
)

data class LenderSummary(
    val totalInvested: Double,
    val activeCount: Int,
    val estimatedReturns: Double
)

data class DashboardStatsResponse(
    val stats: PlatformStats
)

data class PlatformStats(
    val totalLoans: Int,
    val fundedLoans: Int,
    val totalBorrowers: Int,
    val totalLenders: Int,
    val totalVolumeFunded: Double,
    val averageInterestRate: Double,
    val defaultRatePercentage: Double,
    val averageFundingHours: Double
)

data class Repayment(
    val id: String,
    val amount: Double,
    val dueDate: String,
    val paidDate: String? = null,
    val status: String = "PENDING", // PENDING, PAID, OVERDUE
    val installmentNo: Int = 1
)

data class WalletResponse(
    val balance: Double,
    val transactions: List<WalletTransaction>
)

data class WalletMutationResponse(
    val message: String,
    val newBalance: Double,
    val transaction: WalletTransaction
)

data class WalletTransaction(
    val id: String,
    val type: String, // "credit" or "debit"
    val amount: Double,
    val description: String,
    val upiApp: String? = null,
    val upiId: String? = null,
    val status: String = "completed",
    val createdAt: String? = null
)

data class UPIPayload(
    val amount: Double,
    val upiId: String,
    val upiApp: String
)

data class NotificationItem(
    val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: String? = null
)

data class NotificationsResponse(
    val notifications: List<NotificationItem>,
    val unreadCount: Int = 0
)

data class MarkNotificationReadResponse(
    val message: String,
    val notification: NotificationItem
)

data class MarkAllReadResponse(
    val message: String,
    val updatedCount: Int
)

data class ChatbotRequest(
    val query: String,
    val language: String = "en"
)

data class ChatbotResponse(
    val message: String,
    val suggestions: List<String> = emptyList()
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val suggestions: List<String> = emptyList()
)

data class ApiErrorBody(
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

sealed class RepoResult<out T> {
    data class Success<T>(val data: T, val isFromCache: Boolean = false) : RepoResult<T>()
    data class Error(
        val message: String,
        val httpCode: Int? = null,
        val isNetworkError: Boolean = false,
        val isUnauthorized: Boolean = false
    ) : RepoResult<Nothing>()
}
