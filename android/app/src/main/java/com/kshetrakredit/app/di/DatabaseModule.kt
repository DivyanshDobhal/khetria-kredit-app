package com.kshetrakredit.app.di

import android.content.Context
import androidx.room.Room
import com.kshetrakredit.app.data.local.DashboardCacheDao
import com.kshetrakredit.app.data.local.KshetraDatabase
import com.kshetrakredit.app.data.local.LoanDao
import com.kshetrakredit.app.data.local.NotificationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KshetraDatabase {
        return Room.databaseBuilder(
            context,
            KshetraDatabase::class.java,
            "kshetra_kredit_cache.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideLoanDao(db: KshetraDatabase): LoanDao = db.loanDao()

    @Provides
    fun provideDashboardCacheDao(db: KshetraDatabase): DashboardCacheDao = db.dashboardCacheDao()

    @Provides
    fun provideNotificationDao(db: KshetraDatabase): NotificationDao = db.notificationDao()
}
