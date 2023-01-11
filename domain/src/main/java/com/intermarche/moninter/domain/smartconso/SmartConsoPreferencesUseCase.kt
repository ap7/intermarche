package com.intermarche.moninter.domain.smartconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.score.ConsoMieuxForm
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.rx2.await

class SmartConsoPreferencesUseCase(
    val userProfile: UserProfile,
    val accountService: AccountService,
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
        }
    }

    suspend fun getFormAnswers(questionnaireId: Int): Result<SmartConsoPreferences> {
        return runSuspendCatching {
            repository.getSmartConsoPreferencesResponse(
                getAccountId(),
                questionnaireId
            ).await().first
        }
    }

    suspend fun deleteConsoMieuxPrefs(questionnaireId: Int): Result<Boolean> {
        return runSuspendCatching {
            repository.deletePreferences(getAccountId(), questionnaireId).await()
            true
        }
    }

    suspend fun getOptin(): Boolean {
        return userProfile.getAccount()?.optins?.smartConso ?: false
    }

    suspend fun updateOptin(newOptin: Boolean): Result<Boolean> {
        return runSuspendCatching {
            accountService.updateAccount(
                getAccountId(),
                AccountRequestBuilder.createAccountRequest {
                    optins {
                        this.smartConso = newOptin
                    }
                }
            ).await()
            true
        }
    }
}
