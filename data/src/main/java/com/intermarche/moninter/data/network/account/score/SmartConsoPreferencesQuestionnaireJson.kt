package com.intermarche.moninter.data.network.account.score

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class SmartConsoPreferencesQuestionnaireJson(
    @SerializedName("questionnaireId") val questionnaireId: Int,
    @SerializedName("questionnaireLabel") val label: String,
    @SerializedName("description") val description: String,
    @SerializedName("referential") val referentialQuestionnaire:
        SmartConsoPreferencesReferentialQuestionnaire,
    @SerializedName("questions") var questions: List<SmartConsoPreferencesQuestionJson>
)

@Keep
data class ConsoMieuxPrefsFormJson(
    @SerializedName("questionnaireId") val questionnaireId: Int,
    @SerializedName("questionnaireLabel") val label: String,
    @SerializedName("description") val description: String,
    @SerializedName("referential") val referentialQuestionnaire:
        SmartConsoPreferencesReferentialQuestionnaire,
    @SerializedName("steps") var steps: List<ConsoMieuxPrefsFormStepJson>
)

@Keep
data class ConsoMieuxPrefsFormStepJson(
    @SerializedName("step") val step: String,
    @SerializedName("category") val category: String,
    @SerializedName("tooltip") val tooltip: String?,
    @SerializedName("title") val title: String,
    @SerializedName("questions") var questions: List<SmartConsoPreferencesQuestionJson>
)

@Keep
data class SmartConsoPreferencesQuestionJson(
    @SerializedName("questionId") val questionId: Int,
    @SerializedName("questionLabel") val label: String,
    @SerializedName("description") val description: String?,
    @SerializedName("responseTypeId") val responseTypeId: Int,
    @SerializedName("themeId") val themeId: Int,
    @SerializedName("suggestions") val answers: List<SmartConsoPreferencesAnswersJson>?,
    @SerializedName("styleId") val style: String,
    @SerializedName("mandatory") val mandatory: Boolean?
)

@Keep
data class SmartConsoPreferencesThemeJson(
    @SerializedName("id") val themeId: Int,
    @SerializedName("value") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("color") val color: String
)

@Keep
data class SmartConsoPreferencesResponseTypeJson(
    @SerializedName("id") val responseTypeId: Int,
    @SerializedName("value") val label: String
)

@Keep
data class SmartConsoPreferencesAnswersJson(
    @SerializedName("suggestionId") val answerId: Int,
    @SerializedName("suggestion") val label: String,
    @SerializedName("exclusive") val exclusive: Boolean?,
    @SerializedName("picto") val picto: String? = "",
    @SerializedName("explanationTitle") val explanationTitle: String? = null,
    @SerializedName("explanationMessage") val explanationMessage: String? = null
)

@Keep
data class SmartConsoPreferencesReferentialQuestionnaire(
    @SerializedName("themes") val themes: List<SmartConsoPreferencesThemeJson>,
    @SerializedName("responseTypes") val responseTypes: List<SmartConsoPreferencesResponseTypeJson>
)
