package com.intermarche.moninter.domain.savings

import io.reactivex.Single

interface SavingsRepository {
    fun getSavingsByMonths(accountId: String, previousMonths: Int): Single<LoyaltySavings>
    fun getSavingsByYears(accountId: String, year: Int): Single<LoyaltySavings>
}
