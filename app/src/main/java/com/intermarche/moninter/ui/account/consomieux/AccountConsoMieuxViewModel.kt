package com.intermarche.moninter.ui.account.consomieux

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.score.isStepAnswered
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesUseCase
import com.intermarche.moninter.ui.account.management.smartconso.form.recap.ConsoMieuxRecapStep
import com.intermarche.moninter.ui.account.management.smartconso.form.recap.ConsoMieuxRecapUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AccountConsoMieuxViewModelFactory(
    private val reportsUseCase: ReportsUseCase,
    private val consoMieuxUseCase: SmartConsoPreferencesUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountConsoMieuxViewModel(reportsUseCase, consoMieuxUseCase) as T
    }
}

class AccountConsoMieuxViewModel(
    private val reportsUseCase: ReportsUseCase,
    private val consoMieuxUseCase: SmartConsoPreferencesUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _hubUiState = MutableStateFlow(ConsoMieuxRecapUiState())
    val hubUiState: StateFlow<ConsoMieuxRecapUiState> = _hubUiState

    fun getPrefsResponse() {
        viewModelScope.launch(backgroundDispatcher) {
            consoMieuxUseCase.getForm().getOrNull()?.let { safeForm ->
                val responses = consoMieuxUseCase.getFormAnswers(safeForm.questionnaireId)
                val answers = responses.getOrNull()
                val stepsAnswered = safeForm.steps.count { it.isStepAnswered(answers) }
                val maxSteps = safeForm.steps.size
                val stateForm = when (stepsAnswered) {
                    maxSteps -> ConsoMieuxRecapStep.FINISHED
                    0 -> ConsoMieuxRecapStep.ZERO
                    else -> ConsoMieuxRecapStep.IN_PROGRESS
                }
                val stepProgression = (stepsAnswered) * (1f / (maxSteps.toFloat()))
                _hubUiState.update {
                    it.copy(
                        questionsAnswered = safeForm.steps.count { !it.isStepAnswered(answers) },
                        questionsMax = maxSteps,
                        currentStep = stateForm,
                        stepProgression = stepProgression,
                    )
                }
            }
        }
    }
}
