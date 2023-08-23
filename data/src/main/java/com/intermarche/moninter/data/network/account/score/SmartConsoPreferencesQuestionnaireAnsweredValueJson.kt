package com.intermarche.moninter.data.network.account.score

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "question_answers_event")
@Keep
data class SmartConsoPreferencesQuestionnaireAnsweredEvent(
    @PrimaryKey val questionId: Int,
    val answerValue: String?,
    val answers: String?,
    val accountId: String,
    val synced: Boolean,
)

@Keep
data class SmartConsoPreferencesQuestionnaireAnsweredJson(
    @SerializedName("questionnaireId") val questionnaireId: Int,
    @SerializedName("responses") val responses:
    List<SmartConsoPreferencesQuestionnaireAnsweredValueJson>? = emptyList(),
)

@Keep
data class SmartConsoPreferencesQuestionnaireAnsweredValueJson(
    @PrimaryKey @SerializedName("questionId")
    val questionId: Int,
    @SerializedName("responseValue") val responseValue: String?,
    @SerializedName("selectedChoices") val answersChosen: List<SuggestionId>? = emptyList(),
)

@Keep
data class SuggestionId(
    @PrimaryKey @SerializedName("suggestionId")
    val id: Int,
)
