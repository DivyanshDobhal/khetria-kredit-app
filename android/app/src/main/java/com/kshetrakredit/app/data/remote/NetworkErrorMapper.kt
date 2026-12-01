package com.kshetrakredit.app.data.remote

import com.google.gson.Gson
import com.kshetrakredit.app.data.model.ApiErrorBody
import com.kshetrakredit.app.data.model.RepoResult
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object NetworkErrorMapper {
    private val gson = Gson()

    fun <T> mapHttpError(response: Response<T>): RepoResult.Error {
        val code = response.code()
        val rawBody = runCatching { response.errorBody()?.string() }.getOrNull()
        val parsed = runCatching {
            if (!rawBody.isNullOrBlank()) gson.fromJson(rawBody, ApiErrorBody::class.java) else null
        }.getOrNull()

        val serverMessage = parsed?.message
            ?: parsed?.errors?.firstOrNull()?.msg

        val safeMessage = when (code) {
            400 -> serverMessage ?: "Invalid request. Please check your details."
            401 -> serverMessage ?: "Session expired or invalid credentials. Please log in again."
            403 -> serverMessage ?: "You do not have permission for this action."
            404 -> serverMessage ?: "Requested record was not found."
            409 -> serverMessage ?: "Conflict detected. Please refresh and try again."
            422 -> serverMessage ?: "Validation failed. Please check the entered fields."
            429 -> "Too many requests. Please wait a moment and try again."
            in 500..599 -> "Server is temporarily unavailable. Please try again later."
            else -> serverMessage ?: "Request failed (HTTP $code)."
        }

        return RepoResult.Error(
            message = sanitizeMessage(safeMessage),
            httpCode = code,
            isNetworkError = false,
            isUnauthorized = code == 401
        )
    }

    fun mapException(e: Throwable): RepoResult.Error {
        val message = when (e) {
            is SocketTimeoutException -> "Request timed out. Please check your connection and retry."
            is ConnectException -> "Unable to reach Kshetra Kredit server. Ensure the backend is running."
            is UnknownHostException -> "No internet or server connection available."
            is IOException -> "Network connection error. Please check your internet connection."
            else -> "An unexpected error occurred. Please try again."
        }
        return RepoResult.Error(
            message = message,
            httpCode = null,
            isNetworkError = true,
            isUnauthorized = false
        )
    }

    private fun sanitizeMessage(msg: String): String {
        val lower = msg.lowercase()
        return if (lower.contains("prisma") || lower.contains("select ") || lower.contains("postgres") || lower.contains("stack")) {
            "Unable to complete request due to a server error. Please try again."
        } else {
            msg
        }
    }
}
