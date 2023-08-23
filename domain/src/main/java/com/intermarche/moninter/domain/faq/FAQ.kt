package com.intermarche.moninter.domain.faq

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class FAQResponse(
    @SerializedName("FAQ") val faq: List<FAQEntry>,
) : Parcelable

@Parcelize
@Keep
data class FAQEntry(
    @SerializedName("label") val label: String,
    @SerializedName("picto") val picto: String,
    @SerializedName("key") val key: String,
    @SerializedName("entries") val answers: List<FAQQuestion>,
) : Parcelable

@Parcelize
@Keep
data class FAQQuestion(
    @SerializedName("type") val type: String,
    @SerializedName("label") val label: String,
    @SerializedName("values") val values: List<FAQAnswerValues>,
) : Parcelable

@Parcelize
@Keep
data class FAQAnswerValues(
    @SerializedName("type") val type: String,
    @SerializedName("value") val value: String,
    @SerializedName("accessibility") val accessibility: String?,
    @SerializedName("action") val action: FAQAction?,
) : Parcelable

@Parcelize
@Keep
data class FAQAction(
    @SerializedName("type") val type: String,
    @SerializedName("value") val value: String,
) : Parcelable
