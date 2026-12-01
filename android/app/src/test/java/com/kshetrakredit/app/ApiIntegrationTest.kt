package com.kshetrakredit.app

import com.google.gson.Gson
import com.kshetrakredit.app.data.local.SessionManager
import com.kshetrakredit.app.data.model.*
import com.kshetrakredit.app.data.remote.ApiClient
import com.kshetrakredit.app.data.remote.AuthInterceptor
import com.kshetrakredit.app.data.remote.NetworkErrorMapper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FakeSessionManager : SessionManager {
    private var token: String? = null
    private var cachedUser: User? = null
    private var hindi: Boolean = false
    private var dark: Boolean = false
    var unauthorizedTriggered = false

    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    override fun getToken(): String? = token
    override fun saveSession(token: String, user: User) {
        this.token = token
        this.cachedUser = user
    }
    override fun saveCachedUser(user: User) {
        this.cachedUser = user
    }
    override fun getCachedUser(): User? = cachedUser
    override fun clearSession() {
        token = null
        cachedUser = null
    }
    override fun notifyUnauthorized() {
        unauthorizedTriggered = true
        clearSession()
        _unauthorizedEvents.tryEmit(Unit)
    }
    override fun isHindi(): Boolean = hindi
    override fun setHindi(enabled: Boolean) { hindi = enabled }
    override fun isDarkTheme(): Boolean = dark
    override fun setDarkTheme(enabled: Boolean) { dark = enabled }
}

class ApiIntegrationTest {

    private lateinit var server: MockWebServer
    private lateinit var sessionManager: FakeSessionManager
    private lateinit var apiService: com.kshetrakredit.app.data.remote.KshetraApiService
    private val gson = Gson()

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        sessionManager = FakeSessionManager()
        val interceptor = AuthInterceptor(sessionManager)
        val client = ApiClient.createOkHttpClient(interceptor)
        apiService = ApiClient.createService(
            baseUrl = server.url("/").toString(),
            okHttpClient = client,
            gson = gson
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `login does not attach stale token and parses AuthResponse`() = runTest {
        sessionManager.saveSession(
            "stale-token",
            User("u0", "Old", "old@example.com", role = "BORROWER")
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "message": "Login successful",
                      "token": "fresh-jwt-token",
                      "user": {
                        "id": "u1",
                        "name": "Ramesh Sharma",
                        "email": "ramesh@example.com",
                        "role": "BORROWER",
                        "creditScore": 720,
                        "trustScore": 88,
                        "walletBalance": 25000.0
                      }
                    }
                    """.trimIndent()
                )
        )

        val response = apiService.login(LoginRequest("ramesh@example.com", "password123"))
        assertTrue(response.isSuccessful)
        assertEquals("fresh-jwt-token", response.body()?.token)

        val recorded = server.takeRequest()
        assertNull(recorded.getHeader("Authorization"))
        assertEquals("/api/auth/login", recorded.path)
    }

    @Test
    fun `authenticated requests attach Bearer JWT and handle 401 expiry`() = runTest {
        sessionManager.saveSession(
            "valid-jwt-123",
            User("u1", "Priya", "priya@example.com", role = "LENDER")
        )

        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"message":"Invalid or expired token"}"""))

        val response = apiService.getWallet()
        val recorded = server.takeRequest()

        assertEquals("Bearer valid-jwt-123", recorded.getHeader("Authorization"))
        assertEquals(401, response.code())
        assertTrue(sessionManager.unauthorizedTriggered)
        assertNull(sessionManager.getToken())

        val mapped = NetworkErrorMapper.mapHttpError(response)
        assertTrue(mapped.isUnauthorized)
        assertEquals("Invalid or expired token", mapped.message)
    }

    @Test
    fun `marketplace query sends category, maxInterest, maxAmount and maxTerm`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"loans":[]}""")
        )

        val res = apiService.getMarketplaceLoans(
            category = "Agriculture",
            search = "seeds",
            maxInterest = 8.5,
            maxAmount = 50000.0,
            maxTerm = 12
        )
        assertTrue(res.isSuccessful)

        val req = server.takeRequest()
        val url = req.requestUrl!!
        assertEquals("Agriculture", url.queryParameter("category"))
        assertEquals("seeds", url.queryParameter("search"))
        assertEquals("8.5", url.queryParameter("maxInterest"))
        assertEquals("50000.0", url.queryParameter("maxAmount"))
        assertEquals("12", url.queryParameter("maxTerm"))
    }

    @Test
    fun `NetworkErrorMapper sanitizes internal errors and maps HTTP codes cleanly`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500).setBody("""{"message":"Prisma query SELECT * FROM users failed"}"""))
        val res500 = apiService.getDashboardStats()
        val mapped500 = NetworkErrorMapper.mapHttpError(res500)
        assertFalse(mapped500.message.contains("SELECT", ignoreCase = true))
        assertFalse(mapped500.message.contains("Prisma", ignoreCase = true))

        server.enqueue(MockResponse().setResponseCode(403).setBody("""{"message":"Forbidden: requires LENDER"}"""))
        val res403 = apiService.fundLoan("loan-1", FundLoanPayload(1000.0))
        val mapped403 = NetworkErrorMapper.mapHttpError(res403)
        assertEquals(403, mapped403.httpCode)
        assertEquals("Forbidden: requires LENDER", mapped403.message)
    }
}
