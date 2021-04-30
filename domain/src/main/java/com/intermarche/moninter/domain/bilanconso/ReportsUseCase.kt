package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import java.util.*

class ReportsUseCase(val repository: BilanConsoReportsRepository, val userProfile: UserProfile) {

    val accountId = userProfile.getAuthProfile()?.accountId ?: ""

    fun getReportsForMonth(): Single<BilanConsoReports> {
        return repository.getReportsByMonths(accountId, 1).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForTrimester(): Single<BilanConsoReports> {
        return repository.getReportsByMonths(accountId, 3).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForYear(): Single<BilanConsoReports> {
        return repository.getReportsByYear(accountId, Calendar.getInstance().get(Calendar.YEAR)).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForLastYear(): Single<BilanConsoReports> {
        return repository.getReportsByYear(accountId, Calendar.getInstance().apply { add(Calendar.YEAR, -1) }.get(Calendar.YEAR)).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

}
