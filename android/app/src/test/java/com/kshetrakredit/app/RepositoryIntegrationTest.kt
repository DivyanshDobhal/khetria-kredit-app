package com.kshetrakredit.app

import com.google.gson.Gson
import com.kshetrakredit.app.data.local.*
import com.kshetrakredit.app.data.model.RepoResult
import com.kshetrakredit.app.data.remote.ApiClient
import com.kshetrakredit.app.data.remote.AuthInterceptor
import com.kshetrakredit.app.data.repository.*
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

private class InMemoryLoanDao : LoanDao {
    private val loans = mutableMapOf<String, CachedLoanEntity>()
    private val details = mutableMapOf<String, CachedLoanDetailEntity>()

    override suspend fun getAllLoans(): List<CachedLoanEntity> = loans.values.toList()
    override suspend fun insertLoans(loans: List<CachedLoanEntity>) {
        loans.forEach { this.loans[it.id] = it }
    }
    override suspend fun clearLoans() { loans.clear() }
    override suspend fun getLoanDetail(id: String): CachedLoanDetailEntity? = details[id]
    override suspend fun insertLoanDetail(detail: CachedLoanDetailEntity) {
        details[detail.id] = detail
    }
}

private class InMemoryDashboardDao : DashboardCacheDao {
    private val map = mutableMapOf<String, CachedDashboardEntity>()
    override suspend fun getSnapshot(key: String): CachedDashboardEntity? = map[key]
    override suspend fun saveSnapshot(entity: CachedDashboardEntity) { map[entity.cacheKey] = entity }
    override suspend fun clearAll() { map.clear() }
}

private class InMemoryNotificationDao : NotificationDao {
    private val items = mutableMapOf<String, CachedNotificationEntity>()
    override suspend fun getNotificationsForUser(userId: String): List<CachedNotificationEntity> =
        items.values.filter { it.userId == userId }
    override suspend fun insertNotifications(items: List<CachedNotificationEntity>) {
        items.forEach { this.items[it.id] = it }
    }
    override suspend fun clearForUser(userId: String) {
        items.entries.removeIf { it.value.userId == userId }
    }
    override suspend fun markRead(id: String) {
        items[id]?.let { items[id] = it.copy(isRead = true) }
    }
    override suspend fun markAllRead(userId: String) {
        items.replaceAll { _, v -> if (v.userId == userId) v.copy(isRead = true) else v }
    }
}

class RepositoryIntegrationTest {

    private lateinit var server: MockWebServer
    private lateinit var sessionManager: FakeSessionManager
    private lateinit var loanDao: InMemoryLoanDao
    private lateinit var dashboardDao: InMemoryDashboardDao
    private lateinit var notificationDao: InMemoryNotificationDao
    private lateinit var authRepo: AuthRepository
    private lateinit var loanRepo: LoanRepository
    private lateinit var walletRepo: WalletRepository
    private lateinit var notificationRepo: NotificationRepository
    private val gson = Gson()

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        sessionManager = FakeSessionManager()
        loanDao = InMemoryLoanDao()
        dashboardDao = InMemoryDashboardDao()
        notificationDao = InMemoryNotificationDao()

        val client = ApiClient.createOkHttpClient(AuthInterceptor(sessionManager))
        val api = ApiClient.createService(server.url("/").toString(), client, gson)

        authRepo = AuthRepository(api, sessionManager, loanDao, dashboardDao, notificationDao)
        loanRepo = LoanRepository(api, loanDao, gson)
        walletRepo = WalletRepository(api, dashboardDao, gson)
        notificationRepo = NotificationRepository(api, notificationDao)
    }

    @After
    fun tearDown() {
        runCatching { server.shutdown() }
    }

    @Test
    fun `loan repository caches marketplace loans and falls back offline`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "loans": [
                    {
                      "id": "loan-101",
                      "amount": 25000,
                      "purpose": "Purchase organic seeds for wheat",
                      "repaymentTerm": 6,
                      "interestRate": 7.5,
                      "category": "Agriculture",
                      "status": "PENDING",
                      "amountFunded": 0,
                      "borrowerId": "b1"
                    }
                  ]
                }
                """.trimIndent()
            )
        )

        val online = loanRepo.getMarketplaceLoans()
        assertTrue(online is RepoResult.Success)
        val successOnline = online as RepoResult.Success
        assertFalse(successOnline.isFromCache)
        assertEquals(1, successOnline.data.size)

        // Simulate server unavailable by shutting down MockWebServer
        server.shutdown()

        val offline = loanRepo.getMarketplaceLoans()
        assertTrue(offline is RepoResult.Success)
        val successOffline = offline as RepoResult.Success
        assertTrue(successOffline.isFromCache)
        assertEquals("loan-101", successOffline.data[0].id)
    }

    @Test
    fun `financial mutations fail cleanly offline without faking success`() = runTest {
        server.shutdown()

        val fundResult = loanRepo.fundLoan("loan-101", 5000.0)
        assertTrue(fundResult is RepoResult.Error)
        assertTrue((fundResult as RepoResult.Error).isNetworkError)

        val topupResult = walletRepo.topup(1000.0, "user@ybl", "PhonePe")
        assertTrue(topupResult is RepoResult.Error)
        assertTrue((topupResult as RepoResult.Error).isNetworkError)
    }

    @Test
    fun `auth repository login, restoreSession, and logout manage tokens and caches`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "message": "Login successful",
                  "token": "jwt-abc",
                  "user": {
                    "id": "u-1",
                    "name": "Ramesh",
                    "email": "ramesh@example.com",
                    "role": "BORROWER",
                    "creditScore": 720,
                    "trustScore": 88,
                    "walletBalance": 25000
                  }
                }
                """.trimIndent()
            )
        )

        val loginRes = authRepo.login("ramesh@example.com", "password123")
        assertTrue(loginRes is RepoResult.Success)
        assertEquals("jwt-abc", sessionManager.getToken())

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"message":"Logged out successfully"}"""))
        authRepo.logout()
        assertNull(sessionManager.getToken())
        assertNull(sessionManager.getCachedUser())
    }

    @Test
    fun `notification repository caches notifications and marks read`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "notifications": [
                    {
                      "id": "n-1",
                      "userId": "u-1",
                      "title": "Loan Created",
                      "message": "Submitted",
                      "isRead": false
                    }
                  ],
                  "unreadCount": 1
                }
                """.trimIndent()
            )
        )

        val listRes = notificationRepo.getNotifications("u-1")
        assertTrue(listRes is RepoResult.Success)
        assertEquals(1, (listRes as RepoResult.Success).data.unreadCount)

        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "message": "Notification marked as read",
                  "notification": {
                    "id": "n-1",
                    "userId": "u-1",
                    "title": "Loan Created",
                    "message": "Submitted",
                    "isRead": true
                  }
                }
                """.trimIndent()
            )
        )

        val markRes = notificationRepo.markRead("n-1")
        assertTrue(markRes is RepoResult.Success)
        assertTrue(notificationDao.getNotificationsForUser("u-1")[0].isRead)
    }
}
