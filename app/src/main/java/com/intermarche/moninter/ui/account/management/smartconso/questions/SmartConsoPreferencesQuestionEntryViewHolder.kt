package com.intermarche.moninter.ui.account.management.smartconso.questions

import android.content.Context
import android.util.DisplayMetrics
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import androidx.databinding.ObservableInt
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnswerResponseType
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionStyleType
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.score.getChosenValue
import com.intermarche.moninter.domain.score.getColorFromTheme
import com.intermarche.moninter.domain.score.getResponseTypeFromQuestion
import com.intermarche.moninter.domain.score.getThemeFromQuestion
import com.intermarche.moninter.domain.score.hasAnswer
import com.intermarche.moninter.domain.score.hasExlusiveAnswer
import com.intermarche.moninter.domain.score.hasTemporaryAnswer
import com.intermarche.moninter.domain.score.resetTemporaryAnswers
import com.intermarche.moninter.ui.account.management.smartconso.answers.SmartConsoAnswerCheckboxEntryViewHolder
import com.intermarche.moninter.ui.account.management.smartconso.answers.SmartConsoAnswerDateEntryViewModel
import com.intermarche.moninter.ui.account.management.smartconso.answers.SmartConsoAnswerListEntryViewHolder
import com.intermarche.moninter.ui.account.management.smartconso.answers.SmartConsoAnswerRadiogroupEntryViewHolder
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import timber.log.Timber

const val QUESTIONNAIRE_CARD_SMALL_MARGIN = R.dimen.value_8dp
const val QUESTIONNAIRE_CARD_REGULAR_MARGIN = R.dimen.value_16dp
const val QUESTIONNAIRE_CARD_BIG_MARGIN = R.dimen.value_32dp

const val ALPHA_ENABLED = 1f
const val ALPHA_DISABLED = 0.5f

class SmartConsoPreferencesQuestionEntryViewModel(
    val smartConsoPreferencesQuestionEntry: SmartConsoPreferencesQuestion,
    private val smartConsoPreferencesQuestionnaire: SmartConsoPreferencesQuestionnaire,
    private val indexQuestionDisplayed: Int,
    private val questionsSize: Int,
    screenSize: DisplayMetrics,
    var horizontalScroll: Boolean,
    private val onQuestionIgnored: ((SmartConsoPreferencesQuestion) -> Unit)? = null,
    private val onQuestionValidated: ((SmartConsoPreferencesQuestion) -> Unit)? = null,
    override val layout: Int = R.layout.smartconso_preferences_question_page,
    override val variable: Int = BR.model
) : AutobindedViewModel {

    val skipEnabled = ObservableBoolean(isSkipQuestionEnabled())
    val validateEnabled = ObservableBoolean(getEnableValueForButton())
    val validateAlpha = ObservableFloat(getAlphaValueForButton())
    val validateMessage = ObservableInt(getValidationMessage())

    val screenWidth = screenSize.widthPixels
    val screenHeight = screenSize.heightPixels

    private var recyclerViewAnswers: RecyclerView? = null

    val answersAvailable = ObservableArrayList<AutobindedViewModel>().apply {
        createProperAnswerViewHolder(this)
    }

    //region RecyclerView Helpers
    private fun createProperAnswerViewHolder(list: ObservableArrayList<AutobindedViewModel>) {
        when (smartConsoPreferencesQuestionEntry.style) {
            SmartConsoPreferencesQuestionStyleType.CHECKBOX -> {
                val checkboxEntries = smartConsoPreferencesQuestionEntry.answers?.map {
                    SmartConsoAnswerCheckboxEntryViewHolder(
                        it,
                        onAnswerSelectedListener = ::onAnswerSelectedListener,
                        tintColor = getThemeColor()
                    )
                }
                checkboxEntries?.let {
                    list.addAll(it)
                }
            }
            SmartConsoPreferencesQuestionStyleType.LIST -> {
                val listEntries = smartConsoPreferencesQuestionEntry.answers?.map {
                    SmartConsoAnswerListEntryViewHolder(
                        it,
                        onAnswerSelectedListener = ::onAnswerSelectedListener,
                        tintColor = getThemeColor(),
                        layout = R.layout.smartconso_preferences_answer_list
                    )
                }
                listEntries?.let {
                    list.addAll(it)
                }
            }
            SmartConsoPreferencesQuestionStyleType.COLLECTION -> {
                val listEntries = smartConsoPreferencesQuestionEntry.answers?.map {
                    SmartConsoAnswerListEntryViewHolder(
                        it,
                        onAnswerSelectedListener = ::onAnswerSelectedListener,
                        tintColor = getThemeColor(),
                        layout = R.layout.smartconso_preferences_answer_collection
                    )
                }
                listEntries?.let {
                    list.addAll(it)
                }
            }
            SmartConsoPreferencesQuestionStyleType.RADIO -> {
                smartConsoPreferencesQuestionEntry.answers?.let {
                    list.add(
                        SmartConsoAnswerRadiogroupEntryViewHolder(
                            it,
                            onRadioAnswerSelectedListener = ::onRadioAnswerSelectedListener,
                            tintColor = getThemeColor()
                        )
                    )
                }
            }
            SmartConsoPreferencesQuestionStyleType.DATEPICKER -> {
                list.add(
                    SmartConsoAnswerDateEntryViewModel(
                        question = smartConsoPreferencesQuestionEntry,
                        onAnswerValueReceived = ::onAnswerValueReceived,
                        tintColor = getThemeColor()
                    )
                )
            }
            else -> { // Style Type unknown
                Timber.e("SmartConso error, style type unknown, unable to create answers")
            }
        }
    }

    fun getAnswersLayoutManager(view: View): LinearLayoutManager {
        storeRecyclerViewRef(view)
        return when (smartConsoPreferencesQuestionEntry.style) {
            SmartConsoPreferencesQuestionStyleType.COLLECTION
            -> {
                val nbAnswers = (smartConsoPreferencesQuestionEntry.answers?.size) ?: 0
                val columnCount = if (nbAnswers > 4 || nbAnswers == 3) 3 else 2
                GridLayoutManager(view.context, columnCount)
            }
            else -> {
                LinearLayoutManager(view.context, LinearLayoutManager.VERTICAL, false)
            }
        }
    }

    private fun forceRefreshRecycler() {
        recyclerViewAnswers?.post {
            recyclerViewAnswers?.adapter?.notifyDataSetChanged()
        }
    }

    /**
     * If our question if of type SINGLE_SELECT we need to store the reference of the Recyclerview since we need to access the adapter to trigger notifyDatasetChanged
     * (This is used to refresh the whole layout when one item unchecks others)
     */
    private fun storeRecyclerViewRef(view: View) {
        if (view is RecyclerView && (getResponseTypeFromQuestion() == SmartConsoPreferencesAnswerResponseType.SINGLE_SELECT || smartConsoPreferencesQuestionEntry.hasExlusiveAnswer())) {
            recyclerViewAnswers = view
        }
    }

    private fun getResponseTypeFromQuestion(): SmartConsoPreferencesAnswerResponseType? {
        return smartConsoPreferencesQuestionnaire.getResponseTypeFromQuestion(
            smartConsoPreferencesQuestionEntry.responseTypeId
        )?.typeSmartConsoPreferencesAnswer
    }
    //endregion

    //region Answers Suggestions Listeners

    // For Numeric or Text Answers
    private fun onAnswerValueReceived(answerValue: String) {
        smartConsoPreferencesQuestionEntry.temporaryAnsweredValue = answerValue
        updateValidateButton()
    }

    private fun onAnswerSelectedListener(answer: SmartConsoPreferencesQuestionAnswer) {
        var needToRefresh = false

        if ((getResponseTypeFromQuestion() != null && getResponseTypeFromQuestion() == SmartConsoPreferencesAnswerResponseType.SINGLE_SELECT) || answer.exclusive) {
            needToRefresh = true
            smartConsoPreferencesQuestionEntry.answers?.filter { it.answerId != answer.answerId }
                ?.forEach {
                    it.temporarySelected = false
                }
        }

        if (smartConsoPreferencesQuestionEntry.hasExlusiveAnswer() && !answer.exclusive && smartConsoPreferencesQuestionEntry.answers?.any { it.getChosenValue() && it.exclusive } ?: false) {
            // Uncheck the exclusive if others were found checked
            needToRefresh = true
            smartConsoPreferencesQuestionEntry.answers?.firstOrNull { it.getChosenValue() && it.exclusive }?.temporarySelected =
                false
        }

        if (needToRefresh) {
            recyclerViewAnswers?.post {
                recyclerViewAnswers?.adapter?.notifyDataSetChanged()
            }
        }
        updateValidateButton()
    }

    private fun onRadioAnswerSelectedListener(radioAnswerTag: Any) {
        if (radioAnswerTag is Int) {
            smartConsoPreferencesQuestionEntry.answers?.forEach {
                it.temporarySelected = it.answerId == radioAnswerTag
            }
            updateValidateButton()
        }
    }
    //endregion

    //region CTA Listeners
    fun onSkipQuestion() {
        smartConsoPreferencesQuestionEntry.resetTemporaryAnswers()
        forceRefreshRecycler()
        updateValidateButton()
        onQuestionIgnored?.invoke(smartConsoPreferencesQuestionEntry)
    }

    fun onValidateQuestion() {
        // When we validate, we save all the unsaved answers
        smartConsoPreferencesQuestionEntry.apply {
            temporaryAnsweredValue?.let {
                answeredValue = it
            }
            temporaryAnsweredValue = null
            answers?.filter { it.temporarySelected != null }?.forEach {
                it.selected = it.temporarySelected ?: false
                it.temporarySelected = null
            }
        }
        forceRefreshRecycler()
        updateValidateButton()
        onQuestionValidated?.invoke(smartConsoPreferencesQuestionEntry)
    }
    //endregion

    //region UI Databinding Related
    fun leftMargin(context: Context): Float {
        val dimId = if (!horizontalScroll) QUESTIONNAIRE_CARD_REGULAR_MARGIN
        else if (indexQuestionDisplayed == 0) {
            QUESTIONNAIRE_CARD_BIG_MARGIN
        } else {
            QUESTIONNAIRE_CARD_SMALL_MARGIN
        }
        return context.resources.getDimension(dimId)
    }

    fun rightMargin(context: Context): Float {
        val dimId = if (!horizontalScroll) QUESTIONNAIRE_CARD_REGULAR_MARGIN
        else if (questionsSize == indexQuestionDisplayed + 1) {
            QUESTIONNAIRE_CARD_BIG_MARGIN
        } else {
            QUESTIONNAIRE_CARD_SMALL_MARGIN
        }
        return context.resources.getDimension(dimId)
    }

    fun topMargin(context: Context): Float {
        val dimId = when {
            horizontalScroll -> QUESTIONNAIRE_CARD_REGULAR_MARGIN
            indexQuestionDisplayed == 0 -> QUESTIONNAIRE_CARD_BIG_MARGIN
            else -> QUESTIONNAIRE_CARD_SMALL_MARGIN
        }
        return context.resources.getDimension(dimId)
    }

    fun bottomMargin(context: Context): Float {
        val dimId = when {
            horizontalScroll -> QUESTIONNAIRE_CARD_REGULAR_MARGIN
            questionsSize == indexQuestionDisplayed + 1 -> QUESTIONNAIRE_CARD_BIG_MARGIN
            else -> QUESTIONNAIRE_CARD_SMALL_MARGIN
        }
        return context.resources.getDimension(dimId)
    }

    private fun isSkipQuestionEnabled(): Boolean {
        return !((smartConsoPreferencesQuestionEntry.mandatory && !smartConsoPreferencesQuestionEntry.hasAnswer()) || questionsSize == indexQuestionDisplayed + 1)
    }

    fun isMandatoryQuestionEnabled(): Boolean {
        return smartConsoPreferencesQuestionEntry.mandatory
    }

    fun getThemeLabel(): String {
        return smartConsoPreferencesQuestionnaire.getThemeFromQuestion(
            smartConsoPreferencesQuestionEntry.themeId
        )?.name
            ?: ""
    }

    fun getThemeColor(): Int {
        return smartConsoPreferencesQuestionnaire.getThemeFromQuestion(
            smartConsoPreferencesQuestionEntry.themeId
        )?.getColorFromTheme()
            ?: 0
    }

    private fun updateValidateButton() {
        smartConsoPreferencesQuestionEntry.apply {
            answers?.filter { it.temporarySelected != null && it.temporarySelected == it.selected }
                ?.forEach {
                    it.temporarySelected = null
                }
            if (temporaryAnsweredValue != null && temporaryAnsweredValue == answeredValue) {
                temporaryAnsweredValue = null
            }
        }

        validateAlpha.set(getAlphaValueForButton())
        validateEnabled.set(getEnableValueForButton())
        validateMessage.set(getValidationMessage())
        skipEnabled.set(isSkipQuestionEnabled())
    }

    private fun getAlphaValueForButton(): Float {
        return if (smartConsoPreferencesQuestionEntry.hasTemporaryAnswer()) ALPHA_ENABLED else ALPHA_DISABLED
    }

    private fun getEnableValueForButton(): Boolean {
        return smartConsoPreferencesQuestionEntry.hasTemporaryAnswer()
    }

    private fun getValidationMessage(): Int {
        return if (smartConsoPreferencesQuestionEntry.hasAnswer()) R.string.smart_conso_modify else R.string.smart_conso_validate
    }
    //endregion
}
