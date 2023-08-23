package com.intermarche.moninter.data.network.faq

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class FAQResponseJson(
    @SerializedName("FAQ") val faq: List<FAQEntryJson>,
)

@Keep
data class FAQEntryJson(
    @SerializedName("label") val label: String,
    @SerializedName("picto") val picto: String,
    @SerializedName("key") val key: String,
    @SerializedName("entries") val answers: List<FAQAnswerJson>,
)

@Keep
data class FAQAnswerJson(
    @SerializedName("type") val type: String,
    @SerializedName("label") val label: String,
    @SerializedName("values") val values: List<FAQAnswerValuesJson>,
)

@Keep
data class FAQAnswerValuesJson(
    @SerializedName("type") val type: String,
    @SerializedName("value") val value: String,
    @SerializedName("accessibility") val accessibility: String?,
    @SerializedName("action") val action: FAQActionJson?,
)

@Keep
data class FAQActionJson(
    @SerializedName("type") val type: String,
    @SerializedName("value") val value: String,
)
