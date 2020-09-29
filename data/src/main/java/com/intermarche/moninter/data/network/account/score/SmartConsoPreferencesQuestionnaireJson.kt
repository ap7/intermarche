package com.intermarche.moninter.data.network.account.score

import com.google.gson.annotations.SerializedName

data class SmartConsoPreferencesQuestionnaireJson(
        @SerializedName("questionnaireId") val questionnaireId: Int,
        @SerializedName("questionnaireLabel") val label: String,
        @SerializedName("description") val description: String,
        @SerializedName("referential") val referentialQuestionnaire: SmartConsoPreferencesReferentialQuestionnaire,
        @SerializedName("questions") var questions: List<SmartConsoPreferencesQuestionJson>)

data class SmartConsoPreferencesQuestionJson(
        @SerializedName("questionId") val questionId: Int,
        @SerializedName("questionLabel") val label: String,
        @SerializedName("description") val description: String?,
        @SerializedName("responseTypeId") val responseTypeId: Int,
        @SerializedName("themeId") val themeId: Int,
        @SerializedName("suggestions") val answers: List<SmartConsoPreferencesAnswersJson>?,
        @SerializedName("styleId") val style: String,
        @SerializedName("mandatory") val mandatory: Boolean?)

data class SmartConsoPreferencesThemeJson(
        @SerializedName("id") val themeId: Int,
        @SerializedName("value") val name: String,
        @SerializedName("description") val description: String?,
        @SerializedName("picto") val picto: String?,
        @SerializedName("color") val color: String)

data class SmartConsoPreferencesResponseTypeJson(
        @SerializedName("id") val responseTypeId: Int,
        @SerializedName("value") val label: String)

data class SmartConsoPreferencesAnswersJson(
        @SerializedName("suggestionId") val answerId: Int,
        @SerializedName("suggestion") val label: String,
        @SerializedName("exclusive") val exclusive: Boolean?,
        @SerializedName("picto") val picto: String? = "")


data class SmartConsoPreferencesReferentialQuestionnaire(@SerializedName("themes") val themes: List<SmartConsoPreferencesThemeJson>, @SerializedName("responseTypes") val responseTypes: List<SmartConsoPreferencesResponseTypeJson>)
