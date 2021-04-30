package com.intermarche.moninter.domain.bilanconso

import io.reactivex.Single

interface BilanConsoReportsRepository {
    fun getReportsByMonths(accountId: String, previousMonths: Int): Single<BilanConsoReports>
    fun getReportsByYear(accountId: String, year: Int): Single<BilanConsoReports>
}
