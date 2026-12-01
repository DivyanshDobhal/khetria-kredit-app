package com.kshetrakredit.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedLoanEntity::class,
        CachedLoanDetailEntity::class,
        CachedDashboardEntity::class,
        CachedNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KshetraDatabase : RoomDatabase() {
    abstract fun loanDao(): LoanDao
    abstract fun dashboardCacheDao(): DashboardCacheDao
    abstract fun notificationDao(): NotificationDao
}
