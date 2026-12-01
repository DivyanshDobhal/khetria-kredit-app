package com.kshetrakredit.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LoanDao {
    @Query("SELECT * FROM cached_loans ORDER BY updatedAt DESC")
    suspend fun getAllLoans(): List<CachedLoanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoans(loans: List<CachedLoanEntity>)

    @Query("DELETE FROM cached_loans")
    suspend fun clearLoans()

    @Query("SELECT * FROM cached_loan_details WHERE id = :id")
    suspend fun getLoanDetail(id: String): CachedLoanDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoanDetail(detail: CachedLoanDetailEntity)
}

@Dao
interface DashboardCacheDao {
    @Query("SELECT * FROM cached_dashboard_snapshots WHERE cacheKey = :key")
    suspend fun getSnapshot(key: String): CachedDashboardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSnapshot(entity: CachedDashboardEntity)

    @Query("DELETE FROM cached_dashboard_snapshots")
    suspend fun clearAll()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM cached_notifications WHERE userId = :userId ORDER BY updatedAt DESC")
    suspend fun getNotificationsForUser(userId: String): List<CachedNotificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<CachedNotificationEntity>)

    @Query("DELETE FROM cached_notifications WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Query("UPDATE cached_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE cached_notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllRead(userId: String)
}
