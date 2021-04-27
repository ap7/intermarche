package com.intermarche.moninter.domain.bilanconso

import io.reactivex.Single

interface BilanConsoSavingsRepository {
    fun getSavingsByMonths(accountId: String, previousMonths: Int): Single<BilanConsoSavings>
    fun getSavingsByYears(accountId: String, year: Int): Single<BilanConsoSavings>
}
