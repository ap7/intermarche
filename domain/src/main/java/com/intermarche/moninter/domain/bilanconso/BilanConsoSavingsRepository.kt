package com.intermarche.moninter.domain.bilanconso

import io.reactivex.Single

interface BilanConsoSavingsRepository {
    fun getSavings(accountId: String, previousMonths: Int): Single<BilanConsoSavings>
}
