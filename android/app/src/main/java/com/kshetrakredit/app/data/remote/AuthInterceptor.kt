package com.kshetrakredit.app.data.remote

import com.kshetrakredit.app.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val requestBuilder = original.newBuilder()
            .addHeader("Accept", "application/json")

        val token = sessionManager.getToken()
        val path = original.url.encodedPath
        val isAuthEndpoint = path.endsWith("/auth/login") || path.endsWith("/auth/register")

        if (!token.isNullOrBlank() && !isAuthEndpoint) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())
        if (response.code == 401 && !isAuthEndpoint && !token.isNullOrBlank()) {
            sessionManager.notifyUnauthorized()
        }
        return response
    }
}
