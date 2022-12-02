package com.intermarche.moninter.domain.smartconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.score.ConsoMieuxForm
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.rx2.await

class SmartConsoPreferencesUseCase(
    val userProfile: UserProfile,
    val repository: SmartConsoPreferencesRepository,
    private val questionnaireRepository: SmartConsoPreferencesQuestionnaireRepository,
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

    suspend fun getForm(): Result<ConsoMieuxForm> {
        return runSuspendCatching {
            questionnaireRepository.getForm().await()
        }.onFailure {
            return Result.failure(it)
        }
    }
}
