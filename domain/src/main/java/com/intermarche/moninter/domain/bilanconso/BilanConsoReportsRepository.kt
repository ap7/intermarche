package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import io.reactivex.Single

interface BilanConsoReportsRepository {
    fun getReportsByMonths(accountId: String, previousMonths: Int): Single<BilanConsoReports>
    fun getReportsByYear(accountId: String, year: Int): Single<BilanConsoReports>
    fun getProductsByScoreAndMonths(
        accountId: String,
        pdvId: String,
        scoreLevels: List<ScoreLevel>,
        scoreKey: String,
        previousMonths: Int,
    ): Single<List<Product>>

    fun getProductsByScoreAndYear(
        accountId: String,
        pdvId: String,
        scoreLevels: List<ScoreLevel>,
        scoreKey: String,
        year: Int,
    ): Single<List<Product>>

    fun getWarningMessageDisplayState(): Boolean
    fun setWarningMessageDisplayState(seen: Boolean)
}
