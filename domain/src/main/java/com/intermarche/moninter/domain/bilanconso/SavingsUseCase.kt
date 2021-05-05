package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import java.util.*

class SavingsUseCase(val repository: BilanConsoSavingsRepository, val userProfile: UserProfile) {

    fun getAccountId() = userProfile.getAuthProfile()?.accountId ?: ""

    fun getSavingsForMonth(): Single<BilanConsoSavings> {
        return repository.getSavingsByMonths(getAccountId(), 1).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForTrimester(): Single<BilanConsoSavings> {
        return repository.getSavingsByMonths(getAccountId(), 3).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForYear(): Single<BilanConsoSavings> {
        return repository.getSavingsByYears(getAccountId(), Calendar.getInstance().get(Calendar.YEAR)).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForLastYear(): Single<BilanConsoSavings> {
        return repository.getSavingsByYears(getAccountId(), Calendar.getInstance().apply { add(Calendar.YEAR, -1) }.get(Calendar.YEAR)).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }


}
