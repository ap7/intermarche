package com.intermarche.moninter.ui.account.management.smartconso.questionnaire

import android.annotation.SuppressLint
import android.content.Context
import android.util.DisplayMetrics
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.score.getAvailableQuestions
import com.intermarche.moninter.domain.score.getThemeFromQuestion
import com.intermarche.moninter.domain.score.hasAnswer
import com.intermarche.moninter.domain.score.hasTemporaryAnswer
import com.intermarche.moninter.domain.score.isAnswered
import com.intermarche.moninter.domain.score.resetTemporaryAnswers
import com.intermarche.moninter.domain.score.toAnsweredValues
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesFilterOrientation
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireFilters
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesUseCase
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.getPictoTheme
import com.intermarche.moninter.ui.account.management.smartconso.optin.BaseBetaSmartConsoViewModel
import com.intermarche.moninter.ui.account.management.smartconso.questions.QuestionnaireEndCardButtonAction
import com.intermarche.moninter.ui.account.management.smartconso.questions.SmartConsoPreferencesEndQuestionsViewHolder
import com.intermarche.moninter.ui.account.management.smartconso.questions.SmartConsoPreferencesQuestionEntryViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class SmartConsoPreferencesQuestionnaireViewModelFactory(
    private val smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
    val userProfile: UserProfile,
    private val questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
    val smartConsoPreferencesUseCase: SmartConsoPreferencesUseCase,
) {
    fun supply(screenSize: DisplayMetrics, smartConsoPreferences: SmartConsoPreferences? = null) =
        SmartConsoPreferencesQuestionnaireViewModel(
            smartConsoPreferencesRepository = smartConsoPreferencesRepository,
            questionnairePreferencesRepository = questionnairePreferencesRepository,
            screenSize = screenSize,
            userProfile = userProfile,
            smartConsoPreferences = smartConsoPreferences,
            smartConsoPreferencesUseCase = smartConsoPreferencesUseCase,
        )
}

const val SCROLL_NO_DELAY = 0
const val SCROLL_SMALL_DELAY = 500

class SmartConsoPreferencesQuestionnaireViewModel(
    private val smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
    val userProfile: UserProfile,
    val questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
    private val screenSize: DisplayMetrics,
    var smartConsoPreferences: SmartConsoPreferences?,
    private val smartConsoPreferencesUseCase: SmartConsoPreferencesUseCase,
) : BaseBetaSmartConsoViewModel(), LifecycleObserver {

    val compositeDisposable = CompositeDisposable()
    val scrollToPositionAfterUserAction = MutableLiveData<Pair<Int, Int>>()
    val forceRefreshPosition = MutableLiveData<Int>()

    private var lastPositionViewed = 0
    private var answersUpdated = false

    val refreshFilters = MutableLiveData<SmartConsoPreferencesQuestionnaireFilters>().apply {
        value = SmartConsoPreferencesQuestionnaireFilters()
    }

    // Questions & Answers
    var smartConsoPreferencesQuestionnaire: SmartConsoPreferencesQuestionnaire? = null
    private val rawDisplayedQuestionsEntriesList = ArrayList<SmartConsoPreferencesQuestion>()
    val displayedQuestionsEntriesList = ObservableArrayList<AutobindedViewModel>()
    private val answersFilled = HashMap<Int, SmartConsoPreferencesAnsweredValue>()

    // Milestone trigger
    val finishedAllQuestionsLiveData = MutableLiveData<Boolean>()
    val milestoneLiveData =
        MutableLiveData<Pair<SmartConsoQuestionnaireMilestone, SmartConsoPreferencesQuestionnaire?>>()

    // End card button triggered
    val endCardButtonLiveData = MutableLiveData<QuestionnaireEndCardButtonAction>()

    private val fourth = SmartConsoQuestionnaireMilestone.FOURTH
    private val finished = SmartConsoQuestionnaireMilestone.FINISHED

    //region Databinding Utils
    var horizontalScroll =
        ObservableBoolean(refreshFilters.value?.orientation ?: SmartConsoPreferencesFilterOrientation.HORIZONTAL == SmartConsoPreferencesFilterOrientation.HORIZONTAL)
    val themePicto = ObservableInt(0)
    val pictoVisibility = ObservableBoolean(true)
    //endregion

    //region RecyclerView Helpers
    fun getLayoutManager(context: Context): LinearLayoutManager {
        return LinearLayoutManager(
            context,
            if (horizontalScroll.get()) LinearLayoutManager.HORIZONTAL else LinearLayoutManager.VERTICAL,
            false,
        )
    }
    //endregion

    //region Fetching data
    @SuppressLint("CheckResult")
    fun getQuestionnaireData() {
        questionnairePreferencesRepository.getQuestionnaire().subscribe({
            smartConsoPreferencesQuestionnaire = it
            setQuestionsSelection()
            transformQuestionsForAdapter(it.smartConsoPreferencesQuestions)
            refreshColorTheme()
            fourth.seen = false
            finished.seen = false
            initMilestonesStates()
        }, {
            Timber.e(it.toString())
        })
    }

    /**
     * Prefill answers from questions already saved
     */
    private fun setQuestionsSelection() {
        smartConsoPreferences?.let {
            it.answers?.forEach { answersPrefs ->
                smartConsoPreferencesQuestionnaire?.smartConsoPreferencesQuestions?.firstOrNull { item ->
                    item.questionId == answersPrefs.questionId
                }?.apply {
                    answeredValue = answersPrefs.text ?: ""
                    answers?.forEach { item ->
                        item.selected = item.answerId in answersPrefs.answersChosen ?: emptyList()
                    }
                }
            }
        }
    }

    private fun sortQuestionnairesQuestions(
        smartConsoPreferencesQuestions: List<SmartConsoPreferencesQuestion>,
    ): ArrayList<SmartConsoPreferencesQuestion> {
        val listAnsweredQuestions = arrayListOf<SmartConsoPreferencesQuestion>().apply {
            addAll(
                smartConsoPreferencesQuestions.filter { question ->
                    question.answeredValue.isNotEmpty() || question.answers?.any { answers -> answers.selected } ?: false
                },
            )
        }
        val listUnansweredQuestions = arrayListOf<SmartConsoPreferencesQuestion>().apply {
            addAll(
                smartConsoPreferencesQuestions.filter { question ->
                    question.answeredValue.isEmpty() && question.answers?.none { answers -> answers.selected } ?: true
                },
            )
        }

        lastPositionViewed =
            if (listUnansweredQuestions.size > 0 && listAnsweredQuestions.size > 0) listAnsweredQuestions.size else 0
        return arrayListOf<SmartConsoPreferencesQuestion>().apply {
            addAll(listAnsweredQuestions)
            addAll(listUnansweredQuestions)
        }
    }

    private fun transformQuestionsForAdapter(
        smartConsoPreferencesQuestions: List<SmartConsoPreferencesQuestion>,
    ) {
        smartConsoPreferencesQuestionnaire?.let {
            val endQuestionCardOffset = if (!hasQuestionsRemaining()) 1 else 0

            rawDisplayedQuestionsEntriesList.clear()
            rawDisplayedQuestionsEntriesList.addAll(
                sortQuestionnairesQuestions(
                    smartConsoPreferencesQuestions,
                ),
            )
            displayedQuestionsEntriesList.clear()
            displayedQuestionsEntriesList.addAll(
                rawDisplayedQuestionsEntriesList.map { question ->
                    SmartConsoPreferencesQuestionEntryViewModel(
                        question,
                        it,
                        rawDisplayedQuestionsEntriesList.indexOf(question),
                        rawDisplayedQuestionsEntriesList.size + endQuestionCardOffset,
                        screenSize,
                        horizontalScroll.get(),
                        ::onQuestionIgnored,
                        ::onQuestionValidated,
                    )
                },
            )
            scrollToPositionAfterUserAction.value = Pair(lastPositionViewed, SCROLL_SMALL_DELAY)
            displayedQuestionsEntriesList.add(
                SmartConsoPreferencesEndQuestionsViewHolder(
                    screenSize,
                    horizontalScroll.get(),
                    { action -> endCardButtonLiveData.value = action },
                ),
            )
        }
    }

    //endregion

    //region Answers handling
    private fun onQuestionIgnored(smartConsoPreferencesQuestion: SmartConsoPreferencesQuestion) {
        goToNextQuestionIfPossible(smartConsoPreferencesQuestion)
    }

    private fun onQuestionValidated(smartConsoPreferencesQuestion: SmartConsoPreferencesQuestion) {
        storeAnswer(smartConsoPreferencesQuestion.toAnsweredValues())
        goToNextQuestionIfPossible(smartConsoPreferencesQuestion)
    }

    @SuppressLint("CheckResult")
    private fun storeAnswer(answer: SmartConsoPreferencesAnsweredValue) {
        answersUpdated = true
        if (!answersFilled.containsKey(answer.questionId)) {
            answersFilled[answer.questionId] = answer
        }
        smartConsoPreferencesUseCase.storeSmartConsoPreferencesResponse(listOf(answer)).subscribe({
            Timber.d("Answer stored with success")
        }, {
            Timber.e("Error while storing current answer")
        })
        sendAnswers()
    }

    fun sendAnswers() {
        if (answersUpdated) {
            compositeDisposable += smartConsoPreferencesUseCase.sendStoredSmartConsoPreferencesResponse(
                questionnaireId = smartConsoPreferencesQuestionnaire?.questionnaireId
                    ?: 0,
            ).subscribe({
                Timber.d("All prefs answers sent with success")
            }, {
                Timber.e("Error while sending current answers")
            })
        }
    }

    //endregion

    //region Navigation through questions and related UI Updates

    /**
     * We are called here when the SnapHelper detected a change in the recyclerview displayed position
     *
     * 1/ If the previous question was mandatory and NOT answered, we trigger a livedata to go back to this question
     * 2/ Otherwise, we try to store an empty answer (question is ignored) and go to the next item
     */
    fun onNewQuestionDisplayed(position: Int) {
        // Don't trigger code if not needed
        if (position != lastPositionViewed && position < rawDisplayedQuestionsEntriesList.size && lastPositionViewed < rawDisplayedQuestionsEntriesList.size) {
            if ((position > lastPositionViewed) && rawDisplayedQuestionsEntriesList[lastPositionViewed].mandatory && !rawDisplayedQuestionsEntriesList[lastPositionViewed].hasAnswer()) {
                // Force scroll to mandatory question
                scrollToPositionAfterUserAction.value = Pair(lastPositionViewed, SCROLL_NO_DELAY)
            } else {
                if (rawDisplayedQuestionsEntriesList[lastPositionViewed].hasTemporaryAnswer()) {
                    // If the question we swiped had temporary answers, we ignore them and refresh the cell through livedata
                    rawDisplayedQuestionsEntriesList[lastPositionViewed].resetTemporaryAnswers()
                    forceRefreshPosition.value = lastPositionViewed
                }
                lastPositionViewed = position
            }
        }
        if (position < displayedQuestionsEntriesList.size && displayedQuestionsEntriesList[position] is SmartConsoPreferencesEndQuestionsViewHolder) {
            pictoVisibility.set(false)
        } else {
            pictoVisibility.set(true)
            refreshColorTheme()
        }
    }

    private fun refreshColorTheme() {
        smartConsoPreferencesQuestionnaire?.let { safeQuestionnaire ->
            val question = rawDisplayedQuestionsEntriesList[lastPositionViewed]
            safeQuestionnaire.getThemeFromQuestion(question.themeId)?.let {
                it.getPictoTheme()?.let { pictoId ->
                    themePicto.set(pictoId)
                }
            }
        }
    }

    private fun goToNextQuestionIfPossible(
        smartConsoPreferencesQuestion: SmartConsoPreferencesQuestion,
    ) {
        getCurrentPositionFromQuestion(smartConsoPreferencesQuestion)?.let { position ->
            val cardsRemaining = position + 1 < displayedQuestionsEntriesList.size
            val penultimatePos = position + 1 == displayedQuestionsEntriesList.size - 1
            // We auto scroll to the next card only if we have remaining cards AND if we won't trigger the "confetti" screen (either if we skipped some question or if we are modifying an already filled questionnaire)
            if (cardsRemaining && ((!penultimatePos || hasQuestionsRemaining()) || (penultimatePos && finished.seen))) {
                scrollToPositionAfterUserAction.value = Pair(position + 1, SCROLL_NO_DELAY)
            }
        }
        milestoneDisplay()
    }

    private fun initMilestonesStates() {
        fourth.seen = hasReachedFourthQuestions()
        finished.seen = hasFinishedAllQuestions()
    }

    private fun milestoneDisplay() {
        if (hasReachedFourthQuestions()) {
            fourth.seen = true
            milestoneLiveData.value = Pair(fourth, smartConsoPreferencesQuestionnaire)
        }

        if (hasFinishedAllQuestions()) {
            finishedAllQuestionsLiveData.value = true
        }
    }

    private fun hasReachedFourthQuestions() =
        !fourth.seen && rawDisplayedQuestionsEntriesList.count { it.isAnswered() } >= 3

    private fun hasFinishedAllQuestions() = !hasQuestionsRemaining() && !finished.seen

    fun openFinishedDialog() {
        if (!finished.seen) {
            finished.seen = true
            milestoneLiveData.value = Pair(finished, smartConsoPreferencesQuestionnaire)
        }
    }

    private fun hasQuestionsRemaining() = rawDisplayedQuestionsEntriesList.any { !it.isAnswered() }

    private fun getCurrentPositionFromQuestion(
        smartConsoPreferencesQuestion: SmartConsoPreferencesQuestion,
    ): Int? {
        return rawDisplayedQuestionsEntriesList.indexOf(rawDisplayedQuestionsEntriesList.firstOrNull { it.questionId == smartConsoPreferencesQuestion.questionId })
    }

    fun shouldDisplayAlertExit(): Boolean {
        val enoughAnswers =
            answersFilled.size >= 3 || smartConsoPreferences?.answers?.size ?: 0 >= 3
        return !enoughAnswers
    }

    //endregion

    //region Filters Related
    fun updateFilters(newFilters: SmartConsoPreferencesQuestionnaireFilters) {
        horizontalScroll.set(newFilters.orientation == SmartConsoPreferencesFilterOrientation.HORIZONTAL)
        smartConsoPreferencesQuestionnaire?.getAvailableQuestions(newFilters)?.let {
            transformQuestionsForAdapter(sortQuestionnairesQuestions(it))
        }
        refreshFilters.value = newFilters
        refreshColorTheme()
        scrollToPositionAfterUserAction.value = Pair(lastPositionViewed, SCROLL_SMALL_DELAY)
    }

    // We need to inform each of our adapter items the main scroll orientation of the Recyclerview so that they can properly compute their margins
    fun switchScrollMode() {
        displayedQuestionsEntriesList.forEach {
            if (it is SmartConsoPreferencesQuestionEntryViewModel) {
                it.horizontalScroll = horizontalScroll.get()
            }
        }
    }
    //endregion
}
