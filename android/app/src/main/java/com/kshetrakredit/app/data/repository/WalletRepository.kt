package com.kshetrakredit.app.data.repository

import com.google.gson.Gson
import com.kshetrakredit.app.data.local.CachedDashboardEntity
import com.kshetrakredit.app.data.local.DashboardCacheDao
import com.kshetrakredit.app.data.model.RepoResult
import com.kshetrakredit.app.data.model.UPIPayload
import com.kshetrakredit.app.data.model.WalletMutationResponse
import com.kshetrakredit.app.data.model.WalletResponse
import com.kshetrakredit.app.data.remote.KshetraApiService
import com.kshetrakredit.app.data.remote.NetworkErrorMapper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepository @Inject constructor(
    private val apiService: KshetraApiService,
    private val cacheDao: DashboardCacheDao,
    private val gson: Gson
) {
    suspend fun getWallet(userId: String): RepoResult<WalletResponse> {
        val key = "wallet_$userId"
        return try {
            val response = apiService.getWallet()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                cacheDao.saveSnapshot(
                    CachedDashboardEntity(
                        cacheKey = key,
                        jsonPayload = gson.toJson(body),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                RepoResult.Success(body, isFromCache = false)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            val cached = cacheDao.getSnapshot(key)?.let {
                runCatching { gson.fromJson(it.jsonPayload, WalletResponse::class.java) }.getOrNull()
            }
            if (cached != null) {
                RepoResult.Success(cached, isFromCache = true)
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }

    suspend fun topup(amount: Double, upiId: String, upiApp: String): RepoResult<WalletMutationResponse> {
        return try {
            val response = apiService.topupWallet(UPIPayload(amount, upiId.trim(), upiApp))
            if (response.isSuccessful && response.body() != null) {
                RepoResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }

    suspend fun withdraw(amount: Double, upiId: String, upiApp: String): RepoResult<WalletMutationResponse> {
        return try {
            val response = apiService.withdrawWallet(UPIPayload(amount, upiId.trim(), upiApp))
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
