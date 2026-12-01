package com.kshetrakredit.app.data.repository

import com.kshetrakredit.app.data.local.DashboardCacheDao
import com.kshetrakredit.app.data.local.LoanDao
import com.kshetrakredit.app.data.local.NotificationDao
import com.kshetrakredit.app.data.local.SessionManager
import com.kshetrakredit.app.data.model.AuthResponse
import com.kshetrakredit.app.data.model.LoginRequest
import com.kshetrakredit.app.data.model.RegisterRequest
import com.kshetrakredit.app.data.model.RepoResult
import com.kshetrakredit.app.data.model.User
import com.kshetrakredit.app.data.remote.KshetraApiService
import com.kshetrakredit.app.data.remote.NetworkErrorMapper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: KshetraApiService,
    private val sessionManager: SessionManager,
    private val loanDao: LoanDao,
    private val dashboardCacheDao: DashboardCacheDao,
    private val notificationDao: NotificationDao
) {
    fun hasStoredToken(): Boolean = !sessionManager.getToken().isNullOrBlank()

    fun getCachedUser(): User? = sessionManager.getCachedUser()

    suspend fun restoreSession(): RepoResult<User> {
        val token = sessionManager.getToken()
        if (token.isNullOrBlank()) {
            return RepoResult.Error("No active session", httpCode = 401, isUnauthorized = true)
        }
        return try {
            val response = apiService.getCurrentUser()
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!.user
                sessionManager.saveCachedUser(user)
                RepoResult.Success(user, isFromCache = false)
            } else {
                val err = NetworkErrorMapper.mapHttpError(response)
                if (err.isUnauthorized) {
                    sessionManager.clearSession()
                }
                err
            }
        } catch (e: Exception) {
            val cached = sessionManager.getCachedUser()
            if (cached != null) {
                RepoResult.Success(cached, isFromCache = true)
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }

    suspend fun login(email: String, password: String): RepoResult<AuthResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(body.token, body.user)
                RepoResult.Success(body)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        role: String,
        phone: String?
    ): RepoResult<AuthResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password,
                    role = role,
                    phone = phone?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(body.token, body.user)
                RepoResult.Success(body)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }

    suspend fun switchRole(): RepoResult<AuthResponse> {
        return try {
            val response = apiService.switchRole()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(body.token, body.user)
                RepoResult.Success(body)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }

    suspend fun logout() {
        runCatching { apiService.logout() }
        val userId = sessionManager.getCachedUser()?.id
        sessionManager.clearSession()
        dashboardCacheDao.clearAll()
        if (userId != null) {
            notificationDao.clearForUser(userId)
        }
        loanDao.clearLoans()
    }
}
