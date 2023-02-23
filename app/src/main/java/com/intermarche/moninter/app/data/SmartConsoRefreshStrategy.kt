package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.statup.RxStartAppWorker
import io.reactivex.Maybe
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class SmartConsoRefreshStrategy(
    private val scPreferencesRepository: SmartConsoPreferencesRepository,
    private val scPreferencesQuestionnaireRepository: SmartConsoPreferencesQuestionnaireRepository,
    val userProfile: UserProfile
) : RxStartAppWorker() {

    override fun startupWork() {
        if (FeatureFlippingConfig.isEntreeConsomieuxEnabled() &&
            FeatureFlippingConfig.isGlobalSmartConsoEnabled()
        ) {
            compositeDisposable.add(
                Maybe.fromCallable {
                    userProfile.getAuthProfile()?.accountId
                }.flatMapSingleElement { accountId ->
                    scPreferencesQuestionnaireRepository.getQuestionnaire().flatMap {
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
