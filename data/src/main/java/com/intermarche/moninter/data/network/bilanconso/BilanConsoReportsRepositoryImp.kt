package com.intermarche.moninter.data.network.bilanconso

import com.intermarche.moninter.domain.bilanconso.*
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import io.reactivex.Single

class BilanConsoReportsRepositoryImp(private val bilanConsoApi: BilanConsoApi) : BilanConsoReportsRepository {

    override fun getReportsByMonths(accountId: String, previousMonths: Int): Single<BilanConsoReports> {
        return bilanConsoApi.getReports(accountId, previousMonths, null)
                .map { reportJson ->
                    BilanConsoReports(reportJson.toDomain())
                }
    }

    override fun getReportsByYear(accountId: String, year: Int): Single<BilanConsoReports> {
        return bilanConsoApi.getReports(accountId, null, year)
                .map { reportJson ->
                    BilanConsoReports(reportJson.toDomain())
                }
    }
}
