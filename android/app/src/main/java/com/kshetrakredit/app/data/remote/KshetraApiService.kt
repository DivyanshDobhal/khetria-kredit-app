package com.kshetrakredit.app.data.remote

import com.kshetrakredit.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

typealias ApiService = KshetraApiService

interface KshetraApiService {

    // Auth
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("api/auth/me")
    suspend fun getCurrentUser(): Response<CurrentUserResponse>

    @POST("api/auth/switch-role")
    suspend fun switchRole(): Response<AuthResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<LogoutResponse>

    // Loans
    @GET("api/loans")
    suspend fun getMarketplaceLoans(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("minInterest") minInterest: Double? = null,
        @Query("maxInterest") maxInterest: Double? = null,
        @Query("minAmount") minAmount: Double? = null,
        @Query("maxAmount") maxAmount: Double? = null,
        @Query("minTerm") minTerm: Int? = null,
        @Query("maxTerm") maxTerm: Int? = null,
        @Query("status") status: String? = null
    ): Response<LoansResponse>

    @GET("api/loans/{id}")
    suspend fun getLoanById(@Path("id") id: String): Response<LoanDetailResponse>

    @POST("api/loans")
    suspend fun createLoan(@Body payload: CreateLoanPayload): Response<CreateLoanResponse>

    @POST("api/loans/{id}/fund")
    suspend fun fundLoan(@Path("id") id: String, @Body payload: FundLoanPayload): Response<Map<String, Any>>

    @POST("api/loans/repay")
    suspend fun repayInstallment(@Body payload: RepayPayload): Response<Map<String, Any>>

    // Dashboard
    @GET("api/dashboard/my-loans")
    suspend fun getMyLoans(): Response<MyLoansResponse>

    @GET("api/dashboard/my-investments")
    suspend fun getMyInvestments(): Response<MyInvestmentsResponse>

    @GET("api/dashboard/stats")
    suspend fun getDashboardStats(): Response<DashboardStatsResponse>

    // Wallet & UPI
    @GET("api/wallet")
    suspend fun getWallet(): Response<WalletResponse>

    @POST("api/wallet/topup")
    suspend fun topupWallet(@Body payload: UPIPayload): Response<WalletMutationResponse>

    @POST("api/wallet/withdraw")
    suspend fun withdrawWallet(@Body payload: UPIPayload): Response<WalletMutationResponse>

    // Notifications
    @GET("api/notifications")
    suspend fun getNotifications(): Response<NotificationsResponse>

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): Response<MarkNotificationReadResponse>

    @POST("api/notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<MarkAllReadResponse>

    // Chatbot
    @POST("api/chatbot")
    suspend fun askChatbot(@Body request: ChatbotRequest): Response<ChatbotResponse>
}
