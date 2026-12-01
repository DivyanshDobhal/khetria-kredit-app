package com.kshetrakredit.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_loans")
data class CachedLoanEntity(
    @PrimaryKey val id: String,
    val jsonPayload: String,
    val category: String,
    val interestRate: Double,
    val amount: Double,
    val repaymentTerm: Int,
    val updatedAt: Long
)

@Entity(tableName = "cached_loan_details")
data class CachedLoanDetailEntity(
    @PrimaryKey val id: String,
    val jsonPayload: String,
    val updatedAt: Long
)

@Entity(tableName = "cached_dashboard_snapshots")
data class CachedDashboardEntity(
    @PrimaryKey val cacheKey: String,
    val jsonPayload: String,
    val updatedAt: Long
)

@Entity(tableName = "cached_notifications")
data class CachedNotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: String?,
    val updatedAt: Long
)
