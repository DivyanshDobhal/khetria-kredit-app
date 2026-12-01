package com.kshetrakredit.app.data.repository

import com.kshetrakredit.app.data.local.CachedNotificationEntity
import com.kshetrakredit.app.data.local.NotificationDao
import com.kshetrakredit.app.data.model.NotificationItem
import com.kshetrakredit.app.data.model.NotificationsResponse
import com.kshetrakredit.app.data.model.RepoResult
import com.kshetrakredit.app.data.remote.KshetraApiService
import com.kshetrakredit.app.data.remote.NetworkErrorMapper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val apiService: KshetraApiService,
    private val notificationDao: NotificationDao
) {
    suspend fun getNotifications(userId: String): RepoResult<NotificationsResponse> {
        return try {
            val response = apiService.getNotifications()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val now = System.currentTimeMillis()
                notificationDao.clearForUser(userId)
                notificationDao.insertNotifications(
                    body.notifications.map {
                        CachedNotificationEntity(
                            id = it.id,
                            userId = it.userId,
                            title = it.title,
                            message = it.message,
                            isRead = it.isRead,
                            createdAt = it.createdAt,
                            updatedAt = now
                        )
                    }
                )
                RepoResult.Success(body, isFromCache = false)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            val cached = notificationDao.getNotificationsForUser(userId).map {
                NotificationItem(
                    id = it.id,
                    userId = it.userId,
                    title = it.title,
                    message = it.message,
                    isRead = it.isRead,
                    createdAt = it.createdAt
                )
            }
            if (cached.isNotEmpty()) {
                RepoResult.Success(
                    NotificationsResponse(
                        notifications = cached,
                        unreadCount = cached.count { !it.isRead }
                    ),
                    isFromCache = true
                )
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }

    suspend fun markRead(notificationId: String): RepoResult<NotificationItem> {
        return try {
            val response = apiService.markNotificationRead(notificationId)
            if (response.isSuccessful && response.body() != null) {
                notificationDao.markRead(notificationId)
                RepoResult.Success(response.body()!!.notification)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }

    suspend fun markAllRead(userId: String): RepoResult<Unit> {
        return try {
            val response = apiService.markAllNotificationsRead()
            if (response.isSuccessful) {
                notificationDao.markAllRead(userId)
                RepoResult.Success(Unit)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }
}
