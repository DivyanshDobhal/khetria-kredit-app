package com.kshetrakredit.app.data.repository

import com.google.gson.Gson
import com.kshetrakredit.app.data.local.CachedLoanDetailEntity
import com.kshetrakredit.app.data.local.CachedLoanEntity
import com.kshetrakredit.app.data.local.LoanDao
import com.kshetrakredit.app.data.model.CreateLoanPayload
import com.kshetrakredit.app.data.model.FundLoanPayload
import com.kshetrakredit.app.data.model.LoanRequest
import com.kshetrakredit.app.data.model.RepayPayload
import com.kshetrakredit.app.data.model.RepoResult
import com.kshetrakredit.app.data.remote.KshetraApiService
import com.kshetrakredit.app.data.remote.NetworkErrorMapper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoanRepository @Inject constructor(
    private val apiService: KshetraApiService,
    private val loanDao: LoanDao,
    private val gson: Gson
) {
    suspend fun getMarketplaceLoans(
        category: String? = null,
        search: String? = null,
        maxInterest: Double? = null,
        maxAmount: Double? = null,
        maxTerm: Int? = null
    ): RepoResult<List<LoanRequest>> {
        return try {
            val response = apiService.getMarketplaceLoans(
                category = category,
                search = search?.takeIf { it.isNotBlank() },
                maxInterest = maxInterest,
                maxAmount = maxAmount,
                maxTerm = maxTerm
            )
            if (response.isSuccessful && response.body() != null) {
                val loans = response.body()!!.loans
                val now = System.currentTimeMillis()
                // Refresh cache when viewing unfiltered/default marketplace
                if (category == null && search.isNullOrBlank()) {
                    loanDao.clearLoans()
                    loanDao.insertLoans(
                        loans.map { loan ->
                            CachedLoanEntity(
                                id = loan.id,
                                jsonPayload = gson.toJson(loan),
                                category = loan.category,
                                interestRate = loan.interestRate,
                                amount = loan.amount,
                                repaymentTerm = loan.repaymentTerm,
                                updatedAt = now
                            )
                        }
                    )
                }
                RepoResult.Success(loans, isFromCache = false)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            val cached = loanDao.getAllLoans()
                .mapNotNull { runCatching { gson.fromJson(it.jsonPayload, LoanRequest::class.java) }.getOrNull() }
                .filter { loan ->
                    (category == null || loan.category == category) &&
                        (maxInterest == null || loan.interestRate <= maxInterest) &&
                        (maxAmount == null || loan.amount <= maxAmount) &&
                        (maxTerm == null || loan.repaymentTerm <= maxTerm) &&
                        (search.isNullOrBlank() ||
                            loan.purpose.contains(search, ignoreCase = true) ||
                            loan.category.contains(search, ignoreCase = true) ||
                            (loan.borrower?.name?.contains(search, ignoreCase = true) == true))
                }
            if (cached.isNotEmpty()) {
                RepoResult.Success(cached, isFromCache = true)
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }

    suspend fun getLoanById(id: String): RepoResult<LoanRequest> {
        return try {
            val response = apiService.getLoanById(id)
            if (response.isSuccessful && response.body() != null) {
                val loan = response.body()!!.loan
                loanDao.insertLoanDetail(
                    CachedLoanDetailEntity(
                        id = loan.id,
                        jsonPayload = gson.toJson(loan),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                RepoResult.Success(loan, isFromCache = false)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            val cached = loanDao.getLoanDetail(id)?.let {
                runCatching { gson.fromJson(it.jsonPayload, LoanRequest::class.java) }.getOrNull()
            }
            if (cached != null) {
                RepoResult.Success(cached, isFromCache = true)
            } else {
                NetworkErrorMapper.mapException(e)
            }
        }
    }

    suspend fun createLoan(
        amount: Double,
        purpose: String,
        repaymentTerm: Int,
        category: String,
        collateral: String?,
        interestRate: Double
    ): RepoResult<LoanRequest> {
        return try {
            val response = apiService.createLoan(
                CreateLoanPayload(
                    amount = amount,
                    purpose = purpose.trim(),
                    repaymentTerm = repaymentTerm,
                    category = category,
                    collateral = collateral?.trim()?.ifBlank { "None" } ?: "None",
                    interestRate = interestRate
                )
            )
            if (response.isSuccessful && response.body() != null) {
                RepoResult.Success(response.body()!!.loan)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }

    suspend fun fundLoan(loanId: String, amount: Double): RepoResult<Unit> {
        return try {
            val response = apiService.fundLoan(loanId, FundLoanPayload(amount))
            if (response.isSuccessful) {
                RepoResult.Success(Unit)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }

    suspend fun repayInstallment(repaymentId: String): RepoResult<Unit> {
        return try {
            val response = apiService.repayInstallment(RepayPayload(repaymentId))
            if (response.isSuccessful) {
                RepoResult.Success(Unit)
            } else {
                NetworkErrorMapper.mapHttpError(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.mapException(e)
        }
    }
}
