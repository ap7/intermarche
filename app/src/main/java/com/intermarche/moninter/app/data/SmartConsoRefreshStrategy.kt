package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.StartAppWorker
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class SmartConsoRefreshStrategy(
    private val scPreferencesRepository: SmartConsoPreferencesRepository,
    private val scPreferencesQuestionnaireRepository: SmartConsoPreferencesQuestionnaireRepository,
    val userProfile: UserProfile
) : StartAppWorker() {

    override fun work() {
        if (FeatureFlippingConfig.isEntreeConsomieuxEnabled()) {
            val accountId = userProfile.getAuthProfile()?.accountId
            compositeDisposable.add(
                if (accountId == null) {
                    Single.error(Throwable(NoAccountFound()))
                } else {
                    scPreferencesQuestionnaireRepository.getQuestionnaire()
                        .flatMap {
                            scPreferencesRepository.sendSmartConsoPreferencesResponse(
                                accountId = accountId,
                                questionnaireId = it.questionnaireId,
                                questionnaireAnsweredValue = emptyList()
                            )
                        }
                }.subscribeOn(Schedulers.io())
                    .subscribe({
                        Timber.e(it.toString())
                    }, {
                        Timber.e(it)
                    })
            )
        }
    }
}
