package com.kshetrakredit.app.data.repository

import com.google.gson.Gson
import com.kshetrakredit.app.data.local.CachedDashboardEntity
import com.kshetrakredit.app.data.local.DashboardCacheDao
import com.kshetrakredit.app.data.model.MyInvestmentsResponse
import com.kshetrakredit.app.data.model.MyLoansResponse
import com.kshetrakredit.app.data.model.PlatformStats
import com.kshetrakredit.app.data.model.RepoResult
import com.kshetrakredit.app.data.remote.KshetraApiService
import com.kshetrakredit.app.data.remote.NetworkErrorMapper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepository @Inject constructor(
    private val apiService: KshetraApiService,
    private val cacheDao: DashboardCacheDao,
    private val gson: Gson
) {
    suspend fun getMyLoans(userId: String): RepoResult<MyLoansResponse> {
        val key = "my_loans_$userId"
        return try {
            val response = apiService.getMyLoans()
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
                runCatching { gson.fromJson(it.jsonPayload, MyLoansResponse::class.java) }.getOrNull()
            }
            if (cached != null) {
                RepoResult.Success(cached, isFromCache = true)
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }

    suspend fun getMyInvestments(userId: String): RepoResult<MyInvestmentsResponse> {
        val key = "my_investments_$userId"
        return try {
            val response = apiService.getMyInvestments()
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
                runCatching { gson.fromJson(it.jsonPayload, MyInvestmentsResponse::class.java) }.getOrNull()
            }
            if (cached != null) {
                RepoResult.Success(cached, isFromCache = true)
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }

    suspend fun getPlatformStats(): RepoResult<PlatformStats> {
        val key = "platform_stats"
        return try {
            val response = apiService.getDashboardStats()
            if (response.isSuccessful && response.body() != null) {
                val stats = response.body()!!.stats
                cacheDao.saveSnapshot(
                    CachedDashboardEntity(
                        cacheKey = key,
                        jsonPayload = gson.toJson(stats),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                RepoResult.Success(stats, isFromCache = false)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            val cached = cacheDao.getSnapshot(key)?.let {
                runCatching { gson.fromJson(it.jsonPayload, PlatformStats::class.java) }.getOrNull()
            }
            if (cached != null) {
                RepoResult.Success(cached, isFromCache = true)
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }
}
