package com.kshetrakredit.app.data.repository

import com.kshetrakredit.app.data.model.ChatbotRequest
import com.kshetrakredit.app.data.model.ChatbotResponse
import com.kshetrakredit.app.data.model.RepoResult
import com.kshetrakredit.app.data.remote.KshetraApiService
import com.kshetrakredit.app.data.remote.NetworkErrorMapper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatbotRepository @Inject constructor(
    private val apiService: KshetraApiService
) {
    suspend fun ask(query: String, language: String): RepoResult<ChatbotResponse> {
        return try {
            val response = apiService.askChatbot(ChatbotRequest(query.trim(), language))
            if (response.isSuccessful && response.body() != null) {
                RepoResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }
}
