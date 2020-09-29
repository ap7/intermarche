package com.intermarche.moninter.data.network.account.score

import com.intermarche.moninter.domain.score.*
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import java.util.Locale

fun SmartConsoPreferencesQuestionnaireJson.toQuestionnaire(): SmartConsoPreferencesQuestionnaire {
    return SmartConsoPreferencesQuestionnaire(
            questionnaireId = questionnaireId,
            label = label,
            description = description,
            themes = referentialQuestionnaire.themes.map { it.toQuestionnaireTheme() },
            responseType = referentialQuestionnaire.responseTypes.map { it.toQuestionnaireResponseType() },
            smartConsoPreferencesQuestions = questions.filter { question ->
                SmartConsoPreferencesQuestionStyleType.values().any { it.name == question.style.toUpperCase(Locale.getDefault()) }
            }.map { it.toQuestion() })
}

fun SmartConsoPreferencesThemeJson.toQuestionnaireTheme(): SmartConsoPreferencesThemes {
    return SmartConsoPreferencesThemes(
            themeId = themeId,
            name = name,
            description = description,
            picto = picto,
            color = color
     )
}

fun SmartConsoPreferencesResponseTypeJson.toQuestionnaireResponseType(): SmartConsoPreferencesResponseType {
    return SmartConsoPreferencesResponseType(
            responseTypeId = responseTypeId,
            typeSmartConsoPreferencesAnswer = SmartConsoPreferencesAnswerResponseType.valueOf(label.toUpperCase(Locale.getDefault())))
}

fun SmartConsoPreferencesAnswersJson.toQuestionAnswers(): SmartConsoPreferencesQuestionAnswer {
    return SmartConsoPreferencesQuestionAnswer(
            answerId = answerId,
            label = label,
            exclusive = exclusive ?: false,
            picto = picto)
}

fun SmartConsoPreferencesQuestionJson.toQuestion(): SmartConsoPreferencesQuestion {
    return SmartConsoPreferencesQuestion(
            questionId = questionId,
            label = label,
            description = description,
            responseTypeId = responseTypeId,
            themeId = themeId,
            answers = answers?.map { it.toQuestionAnswers() },
            style = SmartConsoPreferencesQuestionStyleType.valueOf(style.toUpperCase(Locale.getDefault())),
            mandatory = mandatory ?: false)
}

fun SmartConsoPreferencesQuestionnaireAnsweredJson.toDomaine(): SmartConsoPreferences {
    return SmartConsoPreferences(questionnaireId, this.responses?.map { it.toQuestionnaireAnsweredValue() }
            ?: emptyList())
}

fun SmartConsoPreferencesQuestionnaireAnsweredValueJson.toQuestionnaireAnsweredValue(): SmartConsoPreferencesAnsweredValue {
    return SmartConsoPreferencesAnsweredValue(
            questionId = questionId,
            text = responseValue,
            answersChosen = answersChosen?.map { it.id } ?: emptyList())
}


fun SmartConsoPreferencesAnsweredValue.toJson(): SmartConsoPreferencesQuestionnaireAnsweredValueJson {
    return SmartConsoPreferencesQuestionnaireAnsweredValueJson(questionId, responseValue = text, answersChosen = answersChosen?.map { SuggestionId(it) }
            ?: emptyList())
}

fun SmartConsoPreferencesAnsweredValue.toEntityDb(accountId: String, synced: Boolean): SmartConsoPreferencesQuestionnaireAnsweredEvent {
    return SmartConsoPreferencesQuestionnaireAnsweredEvent(questionId = questionId, answerValue = text, answers = answersChosen?.joinToString("::")
            ?: "", accountId = accountId, synced = synced)
}

fun SmartConsoPreferencesQuestionnaireAnsweredValueJson.toEntityDb(accountId: String, synced: Boolean): SmartConsoPreferencesQuestionnaireAnsweredEvent {
    return SmartConsoPreferencesQuestionnaireAnsweredEvent(questionId, responseValue, answersChosen?.map { it.id }?.joinToString("::"), synced = synced, accountId = accountId)
}

fun SmartConsoPreferencesQuestionnaireAnsweredEvent.toJson(): SmartConsoPreferencesQuestionnaireAnsweredValueJson {
    return SmartConsoPreferencesQuestionnaireAnsweredValueJson(questionId, answerValue, answers?.split("::")?.toList()?.mapNotNull {
        it.toIntOrNull()
    }?.map {
        SuggestionId(it)
    } ?: emptyList())
}

fun SmartConsoPreferencesQuestionnaireAnsweredEvent.toDomaine(): SmartConsoPreferencesAnsweredValue {
    return SmartConsoPreferencesAnsweredValue(questionId, text = answerValue, answersChosen = answers?.split("::")?.toList()?.mapNotNull { it.toIntOrNull() })
}


