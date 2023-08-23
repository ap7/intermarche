package com.intermarche.moninter.data.network.account.score

import com.intermarche.moninter.domain.score.ConsoMieuxForm
import com.intermarche.moninter.domain.score.ConsoMieuxFormStep
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnswerResponseType
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionStyleType
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.score.SmartConsoPreferencesResponseType
import com.intermarche.moninter.domain.score.SmartConsoPreferencesThemes
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.utils.countryLocale

fun SmartConsoPreferencesQuestionnaireJson.toQuestionnaire(): SmartConsoPreferencesQuestionnaire {
    return SmartConsoPreferencesQuestionnaire(
        questionnaireId = questionnaireId,
        label = label,
        description = description,
        themes = referentialQuestionnaire.themes.map { it.toQuestionnaireTheme() },
        responseType = referentialQuestionnaire.responseTypes.map { it.toQuestionnaireResponseType() },
        smartConsoPreferencesQuestions = questions.filter { question ->
            SmartConsoPreferencesQuestionStyleType.values()
                .any { it.name == question.style.uppercase(countryLocale) }
        }.map { it.toQuestion() },
    )
}

fun ConsoMieuxPrefsFormJson.toForm(): ConsoMieuxForm {
    return ConsoMieuxForm(
        questionnaireId = questionnaireId,
        label = label,
        description = description,
        themes = referentialQuestionnaire.themes.map { it.toQuestionnaireTheme() },
        responseType = referentialQuestionnaire.responseTypes.map { it.toQuestionnaireResponseType() },
        steps = steps.map { step -> step.toSmartConsoPreferencesStep() },
    )
}

fun ConsoMieuxPrefsFormStepJson.toSmartConsoPreferencesStep(): ConsoMieuxFormStep {
    return ConsoMieuxFormStep(
        step,
        category,
        tooltip,
        title,
        questions = questions.filter { question ->
            SmartConsoPreferencesQuestionStyleType.values()
                .any { it.name == question.style.uppercase(countryLocale) }
        }.map { it.toQuestion() },
    )
}

fun SmartConsoPreferencesThemeJson.toQuestionnaireTheme(): SmartConsoPreferencesThemes {
    return SmartConsoPreferencesThemes(
        themeId = themeId,
        name = name,
        description = description,
        color = color,
    )
}

fun SmartConsoPreferencesResponseTypeJson.toQuestionnaireResponseType(): SmartConsoPreferencesResponseType {
    return SmartConsoPreferencesResponseType(
        responseTypeId = responseTypeId,
        typeSmartConsoPreferencesAnswer = SmartConsoPreferencesAnswerResponseType.valueOf(
            label.uppercase(
                countryLocale,
            ),
        ),
    )
}

fun SmartConsoPreferencesAnswersJson.toQuestionAnswers(): SmartConsoPreferencesQuestionAnswer {
    return SmartConsoPreferencesQuestionAnswer(
        answerId = answerId,
        label = label,
        exclusive = exclusive ?: false,
        picto = picto,
        explanationTitle = explanationTitle,
        explanationMessage = explanationMessage,
    )
}

fun SmartConsoPreferencesQuestionJson.toQuestion(): SmartConsoPreferencesQuestion {
    return SmartConsoPreferencesQuestion(
        questionId = questionId,
        label = label,
        description = description,
        responseTypeId = responseTypeId,
        themeId = themeId,
        answers = answers?.map { it.toQuestionAnswers() },
        style = SmartConsoPreferencesQuestionStyleType.valueOf(style.uppercase(countryLocale)),
        mandatory = mandatory ?: false,
    )
}

fun SmartConsoPreferencesQuestionnaireAnsweredJson.toDomaine(): SmartConsoPreferences {
    return SmartConsoPreferences(
        questionnaireId,
        this.responses?.map { it.toQuestionnaireAnsweredValue() }
            ?: emptyList(),
    )
}

fun SmartConsoPreferencesQuestionnaireAnsweredValueJson.toQuestionnaireAnsweredValue(): SmartConsoPreferencesAnsweredValue {
    return SmartConsoPreferencesAnsweredValue(
        questionId = questionId,
        text = responseValue,
        answersChosen = answersChosen?.map { it.id } ?: emptyList(),
    )
}

fun SmartConsoPreferencesAnsweredValue.toJson(): SmartConsoPreferencesQuestionnaireAnsweredValueJson {
    return SmartConsoPreferencesQuestionnaireAnsweredValueJson(
        questionId,
        responseValue = text,
        answersChosen = answersChosen?.map { SuggestionId(it) }
            ?: emptyList(),
    )
}

fun SmartConsoPreferencesAnsweredValue.toEntityDb(
    accountId: String,
    synced: Boolean,
): SmartConsoPreferencesQuestionnaireAnsweredEvent {
    return SmartConsoPreferencesQuestionnaireAnsweredEvent(
        questionId = questionId,
        answerValue = text,
        answers = answersChosen?.joinToString("::")
            ?: "",
        accountId = accountId,
        synced = synced,
    )
}

fun SmartConsoPreferencesQuestionnaireAnsweredValueJson.toEntityDb(
    accountId: String,
    synced: Boolean,
): SmartConsoPreferencesQuestionnaireAnsweredEvent {
    return SmartConsoPreferencesQuestionnaireAnsweredEvent(
        questionId,
        responseValue,
        answersChosen?.map { it.id }?.joinToString("::"),
        synced = synced,
        accountId = accountId,
    )
}

fun SmartConsoPreferencesQuestionnaireAnsweredEvent.toJson(): SmartConsoPreferencesQuestionnaireAnsweredValueJson {
    return SmartConsoPreferencesQuestionnaireAnsweredValueJson(
        questionId,
        answerValue,
        answers?.split("::")?.toList()?.mapNotNull {
            it.toIntOrNull()
        }?.map {
            SuggestionId(it)
        } ?: emptyList(),
    )
}

fun SmartConsoPreferencesQuestionnaireAnsweredEvent.toDomaine(): SmartConsoPreferencesAnsweredValue {
    return SmartConsoPreferencesAnsweredValue(
        questionId,
        text = answerValue,
        answersChosen = answers?.split("::")?.toList()?.mapNotNull { it.toIntOrNull() },
    )
}
