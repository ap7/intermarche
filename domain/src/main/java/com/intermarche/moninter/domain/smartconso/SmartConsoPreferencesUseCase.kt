package com.intermarche.moninter.domain.smartconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import io.reactivex.Completable
import io.reactivex.Single

class SmartConsoPreferencesUseCase(
    val userProfile: UserProfile,
    val repository: SmartConsoPreferencesRepository
) {

    fun getAccountId() = userProfile.getAuthProfile()?.accountId ?: ""

    fun storeSmartConsoPreferencesResponse(
        questionnaireAnsweredValue: List<SmartConsoPreferencesAnsweredValue>
    ): Completable {
        return repository.insertNewAnswersInDb(false, questionnaireAnsweredValue, getAccountId())
    }

    fun sendStoredSmartConsoPreferencesResponse(questionnaireId: Int): Single<Boolean> {
        return repository.sendStoredSmartConsoPreferencesResponses(getAccountId(), questionnaireId)
    }
}
