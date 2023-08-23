package com.intermarche.moninter.domain.score

import android.graphics.Color
import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesFilterQuestionsType
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireFilters
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class SmartConsoPreferencesQuestionnaire(
    val questionnaireId: Int,
    val label: String,
    val description: String,
    val themes: List<SmartConsoPreferencesThemes>,
    val responseType: List<SmartConsoPreferencesResponseType>,
    var smartConsoPreferencesQuestions: List<SmartConsoPreferencesQuestion>,
) : Parcelable

fun SmartConsoPreferencesQuestionnaire.getAvailableQuestions(
    filters: SmartConsoPreferencesQuestionnaireFilters,
): List<SmartConsoPreferencesQuestion> {
    return smartConsoPreferencesQuestions.filter {
        if (filters.themesSelected.isEmpty()) {
            true
        } else {
            filters.themesSelected.contains(it.themeId)
        }
    }.filter {
        when (filters.filteredQuestionsType) {
            SmartConsoPreferencesFilterQuestionsType.ANSWERED -> {
                it.answers?.any { answer ->
                    answer.selected
                } ?: false
            }
            SmartConsoPreferencesFilterQuestionsType.UNANSWERED -> {
                it.answers?.none { answer ->
                    answer.selected
                } ?: false
            }
            else -> {
                true
            }
        }
    }
}

fun SmartConsoPreferencesQuestionnaire.getThemeFromQuestion(themeId: Int): SmartConsoPreferencesThemes? {
    return themes.firstOrNull {
        it.themeId == themeId
    }
}

fun SmartConsoPreferencesQuestionnaire.getResponseTypeFromQuestion(typeId: Int): SmartConsoPreferencesResponseType? {
    return responseType.firstOrNull {
        it.responseTypeId == typeId
    }
}

@Parcelize
@Keep
data class SmartConsoPreferencesThemes(
    val themeId: Int,
    val name: String,
    val description: String?,
    val color: String,
) : Parcelable

fun SmartConsoPreferencesThemes.getColorFromTheme() = Color.parseColor(color)

@Parcelize
@Keep
data class SmartConsoPreferencesResponseType(
    val responseTypeId: Int,
    val typeSmartConsoPreferencesAnswer: SmartConsoPreferencesAnswerResponseType,
) : Parcelable

@Parcelize
@Keep
enum class SmartConsoPreferencesAnswerResponseType : Parcelable {
    SINGLE_SELECT,
    MULTI_SELECT,
    NUMERIC,
}

@Parcelize
@Keep
data class ConsoMieuxForm(
    val questionnaireId: Int,
    val label: String,
    val description: String,
    val themes: List<SmartConsoPreferencesThemes>,
    val responseType: List<SmartConsoPreferencesResponseType>,
    val steps: List<ConsoMieuxFormStep>,
) : Parcelable

@Parcelize
@Keep
data class ConsoMieuxFormStep(
    val step: String,
    val category: String,
    val tooltip: String?,
    val title: String,
    val questions: List<SmartConsoPreferencesQuestion>,
) : Parcelable

fun ConsoMieuxFormStep.areQuestionsAnswered(answers: List<Pair<Int, Any>>): Boolean {
    questions.forEach { question ->
        if (answers.none { it.first == question.questionId }) return false
    }
    return true
}

fun ConsoMieuxFormStep.isStepAnswered(prefs: SmartConsoPreferences?): Boolean {
    return questions.any { question ->
        prefs?.answers?.any { it.questionId == question.questionId } ?: false
    }
}

@Parcelize
@Keep
data class SmartConsoPreferencesQuestion(
    val questionId: Int,
    val label: String,
    val description: String?,
    val responseTypeId: Int,
    val themeId: Int,
    val answers: List<SmartConsoPreferencesQuestionAnswer>?,
    val style: SmartConsoPreferencesQuestionStyleType,
    val mandatory: Boolean,
    var answeredValue: String = "",
    var temporaryAnsweredValue: String? = null,
) : Parcelable

fun SmartConsoPreferencesQuestion.isAnswered(): Boolean {
    return (answeredValue.isNotEmpty() || temporaryAnsweredValue != null) || (answers?.any { it.selected } == true || answers?.any { it.temporarySelected != null } == true)
}

fun SmartConsoPreferencesQuestion.hasExlusiveAnswer(): Boolean {
    return answers?.any { it.exclusive } ?: false
}

fun SmartConsoPreferencesQuestion.hasTemporaryAnswer(): Boolean {
    return temporaryAnsweredValue?.isNotEmpty() ?: false || (answers?.any { it.temporarySelected != null } == true)
}

fun SmartConsoPreferencesQuestion.hasAnswer(): Boolean {
    return answeredValue.isNotEmpty() || (answers?.any { it.selected } == true)
}

fun SmartConsoPreferencesQuestion.resetTemporaryAnswers() {
    temporaryAnsweredValue = null
    answers?.filter { it.temporarySelected != null }?.forEach {
        it.temporarySelected = null
    }
}

@Parcelize
@Keep
enum class SmartConsoPreferencesQuestionStyleType : Parcelable {
    NUMERIC,
    LITTERAL,
    RADIO,
    CHECKBOX,
    COLLECTION,
    LIST,
    DATEPICKER,
}

@Parcelize
@Keep
data class SmartConsoPreferencesQuestionAnswer(
    val answerId: Int,
    val label: String,
    val picto: String?,
    var exclusive: Boolean = false,
    var selected: Boolean = false,
    var temporarySelected: Boolean? = null,
    val explanationTitle: String? = null,
    val explanationMessage: String? = null,
) : Parcelable

fun SmartConsoPreferencesQuestionAnswer.getChosenValue(): Boolean {
    return (temporarySelected ?: selected)
}
