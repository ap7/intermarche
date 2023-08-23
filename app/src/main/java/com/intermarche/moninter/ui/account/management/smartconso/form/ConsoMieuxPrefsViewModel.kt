package com.intermarche.moninter.ui.account.management.smartconso.form

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.score.ConsoMieuxForm
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionStyleType
import com.intermarche.moninter.domain.score.areQuestionsAnswered
import com.intermarche.moninter.domain.score.isStepAnswered
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesUseCase
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.account.management.smartconso.answers.MIN_AGE
import com.intermarche.moninter.ui.account.management.smartconso.answers.YEAR_DEFAULT
import com.intermarche.moninter.ui.account.management.smartconso.answers.YEAR_SUB_MINI
import com.intermarche.moninter.ui.account.management.smartconso.optin.BaseBetaSmartConsoViewModel
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import timber.log.Timber

class ConsoMieuxPrefsViewModelFactory(
    val smartConsoPreferencesUseCase: SmartConsoPreferencesUseCase,
    val tagManager: TagManager,
    val now: Now,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ConsoMieuxPrefsViewModel(smartConsoPreferencesUseCase, tagManager, now) as T
    }
}

@Suppress("TooManyFunctions")
class ConsoMieuxPrefsViewModel(
    private val smartConsoPreferencesUseCase: SmartConsoPreferencesUseCase,
    private val tagManager: TagManager,
    private val now: Now,
    @BackgroundDispatcher private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseBetaSmartConsoViewModel(), LifecycleObserver {

    val compositeDisposable = CompositeDisposable()

    private val _formUiState = MutableStateFlow(SmartConsoQuestionnaireUiState())
    val formUiState: StateFlow<SmartConsoQuestionnaireUiState> = _formUiState

    val navigationReceived = MutableLiveData<ConsoMieuxFormNavigation>()

    var dateInfos: Triple<Int, Int, Int> = updateDateInfos()

    fun getQuestionnaireData(smartConsoPreferences: SmartConsoPreferences?) {
        viewModelScope.launch(backgroundDispatcher) {
            val formResponse = smartConsoPreferencesUseCase.getForm()
            if (formResponse.isSuccess) {
                formResponse.getOrNull()?.let { questionnaire ->
                    _formUiState.update {
                        it.copy(
                            totalSteps = questionnaire.steps.size,
                            questionnaire = questionnaire,
                        )
                    }
                    setQuestionsSelection(smartConsoPreferences, questionnaire)
                }
            } else {
                Timber.e(formResponse.exceptionOrNull())
            }
        }
    }

    private fun setQuestionsSelection(
        smartConsoPreferences: SmartConsoPreferences?,
        questionnaire: ConsoMieuxForm,
    ) {
        val previousAnswers = arrayListOf<Pair<Int, Any>>()
        smartConsoPreferences?.let {
            it.answers?.forEach { question ->
                question.text?.let { value ->
                    previousAnswers.add(Pair(question.questionId, value))
                }
                question.answersChosen?.forEach { answerId ->
                    previousAnswers.add(Pair(question.questionId, answerId))
                }
            }
            it.answers?.let { restoreDateIfFound(it, questionnaire) }
            var newIndex = -1
            questionnaire.steps.forEachIndexed { index, consoMieuxFormStep ->
                if (consoMieuxFormStep.isStepAnswered(smartConsoPreferences)) newIndex = index
            }
            if (newIndex + 1 == questionnaire.steps.size) {
                newIndex = 0
            } else if (newIndex + 1 < questionnaire.steps.size) newIndex++
            _formUiState.update { uiState ->
                uiState.copy(
                    answers = previousAnswers,
                    nextAllowed = isNextStepAllowed(previousAnswers),
                    currentPosition = newIndex,
                    stepProgression = (newIndex) * (1f / (questionnaire.steps.size - 1f)),
                )
            }
        }
    }

    private fun restoreDateIfFound(
        answers: List<SmartConsoPreferencesAnsweredValue>,
        questionnaire: ConsoMieuxForm,
    ) {
        questionnaire.steps.firstNotNullOfOrNull {
            it.questions.firstOrNull { it.style == SmartConsoPreferencesQuestionStyleType.DATEPICKER }
        }?.let { dateQuestion ->
            answers.firstOrNull { it.questionId == dateQuestion.questionId }?.let {
                it.text?.toIntOrNull()?.let { dateInfos = updateDateInfos(it) }
            }
        }
    }

    private fun sendAnswers() {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                val answersToSend = _formUiState.value.answers.groupBy {
                    it.first
                }.map {
                    val value = it.value.firstOrNull { it.second is String }?.second as? String
                    val answers = it.value.filter { it.second is Int }.map { it.second as Int }
                    SmartConsoPreferencesAnsweredValue(it.key, value, answers)
                }
                smartConsoPreferencesUseCase.storeSmartConsoPreferencesResponse(answersToSend)
                    .await()
                smartConsoPreferencesUseCase.sendStoredSmartConsoPreferencesResponse(
                    _formUiState.value.questionnaire?.questionnaireId ?: 0,
                ).await()
            }.onFailure {
                Timber.e(it)
            }
        }
    }

    fun goToNextQuestion() {
        viewModelScope.launch(backgroundDispatcher) {
            if (_formUiState.value.currentPosition + 1 < _formUiState.value.totalSteps) {
                _formUiState.update {
                    it.copy(
                        currentPosition = it.currentPosition + 1,
                        stepProgression = (it.currentPosition + 1) * (1f / (it.totalSteps - 1f)),
                        bottomsheetData = null,
                    )
                }
            } else {
                sendAnswers()
                _formUiState.update {
                    it.copy(
                        showEnd = true,
                    )
                }
            }
        }
    }

    private fun goToPreviousQuestion() {
        viewModelScope.launch(backgroundDispatcher) {
            if (_formUiState.value.showEnd) {
                _formUiState.update {
                    it.copy(
                        showEnd = false,
                    )
                }
            } else {
                _formUiState.update {
                    it.copy(
                        currentPosition = it.currentPosition - 1,
                        stepProgression = (it.currentPosition - 1) * (1f / (it.totalSteps - 1f)),
                        bottomsheetData = null,
                    )
                }
            }
        }
    }

    fun backReceived(forceLeave: Boolean = false) {
        viewModelScope.launch(backgroundDispatcher) {
            if (_formUiState.value.currentPosition > 0 && !forceLeave) {
                goToPreviousQuestion()
            } else {
                val mandatoryQuestions = _formUiState.value.questionnaire?.steps?.sumOf {
                    it.questions.count { it.mandatory }
                } ?: 0
                if (_formUiState.value.answers.size >= mandatoryQuestions) {
                    sendAnswers()
                    tagFormStats(false)
                    navigationReceived.postValue(ConsoMieuxFormNavigation.FINISH)
                } else {
                    navigationReceived.postValue(ConsoMieuxFormNavigation.WARNING)
                }
            }
        }
    }

    fun updateAnswer(question: SmartConsoPreferencesQuestion, suggestionId: Int) {
        viewModelScope.launch(backgroundDispatcher) {
            val answer = Pair(question.questionId, suggestionId)
            val oldAnswers = _formUiState.value.answers.toMutableList()
            val newAnswers = if (question.style == SmartConsoPreferencesQuestionStyleType.RADIO) {
                val tempAnswers = oldAnswers.filter {
                    it.first != question.questionId
                }.toMutableList()
                tempAnswers.add(answer)
                tempAnswers
            } else {
                val index = oldAnswers.indexOf(answer)
                if (index != -1) {
                    oldAnswers.removeAt(index)
                } else {
                    oldAnswers.add(answer)
                }
                oldAnswers
            }
            _formUiState.update {
                it.copy(
                    answers = newAnswers.toList(),
                    nextAllowed = isNextStepAllowed(newAnswers),
                    bottomsheetData = null,
                )
            }
        }
    }

    fun updateDateAnswer(question: SmartConsoPreferencesQuestion, value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            val answers = _formUiState.value.answers.toMutableList()
            answers.removeAll { it.first == question.questionId }
            answers.add(Pair(question.questionId, value))
            _formUiState.update {
                it.copy(
                    answers = answers.toList(),
                    nextAllowed = isNextStepAllowed(answers),
                )
            }
            value.toIntOrNull()?.let {
                dateInfos = updateDateInfos(it)
            }
        }
    }

    private fun updateDateInfos(defaultDate: Int = YEAR_DEFAULT): Triple<Int, Int, Int> {
        return Triple(
            now.localDate().year - YEAR_SUB_MINI,
            now.localDate().year - MIN_AGE,
            defaultDate,
        )
    }

    private fun isNextStepAllowed(answers: List<Pair<Int, Any>>): Boolean {
        return if (_formUiState.value.currentPosition == 0) {
            _formUiState.value.questionnaire?.steps?.get(0)?.areQuestionsAnswered(answers) ?: false
        } else {
            true
        }
    }

    fun displayExplanation(answer: SmartConsoPreferencesQuestionAnswer) {
        _formUiState.update {
            it.copy(
                bottomsheetData = Pair(
                    answer.explanationTitle ?: "",
                    answer.explanationMessage ?: "",
                ),
            )
        }
    }

    fun tagFormStats(finished: Boolean) {
        tagManager.updateConsoMieuxInfos(
            formUiState.value.answers.distinctBy { it.first }.size,
            finished,
        )
    }
}

data class SmartConsoQuestionnaireUiState(
    val currentPosition: Int = 0,
    val totalSteps: Int = 0,
    val questionnaire: ConsoMieuxForm? = null,
    val answers: List<Pair<Int, Any>> = emptyList(),
    val stepProgression: Float = 0.0f,
    val nextAllowed: Boolean = false,
    val showEnd: Boolean = false,
    val bottomsheetData: Pair<String, String>? = null,
)

enum class ConsoMieuxFormNavigation {
    FINISH,
    WARNING,
}
