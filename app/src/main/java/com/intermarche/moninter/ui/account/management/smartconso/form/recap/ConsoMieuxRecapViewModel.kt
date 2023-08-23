package com.intermarche.moninter.ui.account.management.smartconso.form.recap

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.score.ConsoMieuxForm
import com.intermarche.moninter.domain.score.isStepAnswered
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConsoMieuxRecapViewModelFactory(
    val useCase: SmartConsoPreferencesUseCase,
    val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ConsoMieuxRecapViewModel(
            useCase,
            updateAccountInformationsUseCase,
        ) as T
    }
}

class ConsoMieuxRecapViewModel(
    private val useCase: SmartConsoPreferencesUseCase,
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), LifecycleObserver {

    private val _recapUiState = MutableStateFlow(ConsoMieuxRecapUiState())
    val recapUiState: StateFlow<ConsoMieuxRecapUiState> = _recapUiState

    var answers: SmartConsoPreferences? = null
    var form: ConsoMieuxForm? = null

    fun getPrefsResponse() {
        viewModelScope.launch(backgroundDispatcher) {
            fetchOptin()
            useCase.getForm().getOrNull()?.let { safeForm ->
                val responses = useCase.getFormAnswers(safeForm.questionnaireId)
                answers = responses.getOrNull()
                form = safeForm
                val stepsAnswered = safeForm.steps.count { it.isStepAnswered(answers) }
                val maxSteps = safeForm.steps.size
                val stateForm = when (stepsAnswered) {
                    maxSteps -> ConsoMieuxRecapStep.FINISHED
                    0 -> ConsoMieuxRecapStep.ZERO
                    else -> ConsoMieuxRecapStep.IN_PROGRESS
                }
                val stepProgression = (stepsAnswered) * (1f / (maxSteps.toFloat()))
                _recapUiState.update {
                    it.copy(
                        questionsAnswered = stepsAnswered,
                        questionsMax = maxSteps,
                        currentStep = stateForm,
                        stepProgression = stepProgression,
                    )
                }
            }
        }
    }

    private fun fetchOptin() {
        viewModelScope.launch(backgroundDispatcher) {
            _recapUiState.update {
                it.copy(optin = useCase.getOptin())
            }
        }
    }

    fun updateOptin(newValue: Boolean) {
        viewModelScope.launch(backgroundDispatcher) {
            val accountRequest = AccountRequestBuilder.createAccountRequest {
                optins {
                    this.smartConso = newValue
                }
            }
            updateAccountInformationsUseCase.execute(accountRequest)
                .onSuccess {
                    fetchOptin()
                    if (!newValue) {
                        deleteConsoMieuxPreferences()
                    }
                }
        }
    }

    fun deleteConsoMieuxPreferences() {
        form?.let {
            viewModelScope.launch(backgroundDispatcher) {
                val result = useCase.deleteConsoMieuxPrefs(it.questionnaireId)
                if (result.isSuccess) {
                    getPrefsResponse()
                }
            }
        }
    }
}

data class ConsoMieuxRecapUiState(
    val questionsAnswered: Int = 0,
    val questionsMax: Int = 0,
    val optin: Boolean? = null,
    val currentStep: ConsoMieuxRecapStep = ConsoMieuxRecapStep.ZERO,
    val stepProgression: Float = 0f,
)

enum class ConsoMieuxRecapStep {
    ZERO,
    IN_PROGRESS,
    FINISHED,
}
