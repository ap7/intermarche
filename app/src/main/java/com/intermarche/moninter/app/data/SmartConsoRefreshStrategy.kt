package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.StartAppWorker
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.ui.account.management.smartconso.recap.NoAccountFound
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class SmartConsoRefreshStrategy(private val smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
                                private val smartConsoPreferencesQuestionnaireRepository: SmartConsoPreferencesQuestionnaireRepository,
                                val userProfile: UserProfile) : StartAppWorker() {


    override fun work() {
        if (!LocalFeatureFlipping.isSmartConsoQuestionnaireEnabled()) return
        val accountId = userProfile.getAuthProfile()?.accountId
        compositeDisposable.add(
                if (accountId == null) {
                    Single.error(Throwable(NoAccountFound()))
                } else {
                    smartConsoPreferencesQuestionnaireRepository.getQuestionnaire()
                            .flatMap {
                                smartConsoPreferencesRepository.sendSmartConsoPreferencesResponse(accountId = accountId, questionnaireId = it.questionnaireId, questionnaireAnsweredValue = emptyList())
                            }
                }.subscribeOn(Schedulers.io())
                        .subscribe({
                            Timber.e(it.toString())
                        }, {
                            Timber.e(it)
                        }))
    }
}
