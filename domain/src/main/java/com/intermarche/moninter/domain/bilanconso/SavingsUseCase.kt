package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class SavingsUseCase(val repository: BilanConsoSavingsRepository, val userProfile: UserProfile) {

    fun getCurrentMonthSavings(): Single<BilanConsoSavings> {
        return repository.getSavings(userProfile.getAuthProfile()?.accountId ?: "", 1)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }

    fun getSpendableMoneyAvailable(): Single<BilanConsoSavings> {
        return repository.getSavings(userProfile.getAuthProfile()?.accountId ?: "", 1)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }

}
