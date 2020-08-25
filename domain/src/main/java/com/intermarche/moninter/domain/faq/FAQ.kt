package com.intermarche.moninter.domain.faq

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class FAQResponse(
        @SerializedName("FAQ") val faq: List<FAQEntry>
) : Parcelable

@Parcelize
data class FAQEntry(
        @SerializedName("label") val label: String,
        @SerializedName("picto") val picto: String,
        @SerializedName("key") val key: String,
        @SerializedName("entries") val answers: List<FAQQuestion>
) : Parcelable

@Parcelize
data class FAQQuestion(
        @SerializedName("type") val type: String,
        @SerializedName("label") val label: String,
        @SerializedName("values") val values: List<FAQAnswerValues>
) : Parcelable

@Parcelize
data class FAQAnswerValues(
        @SerializedName("type") val type: String,
        @SerializedName("value") val value: String,
        @SerializedName("accessibility") val accessibility: String?,
        @SerializedName("action") val action: FAQAction?
) : Parcelable

@Parcelize
data class FAQAction(
        @SerializedName("type") val type: String,
        @SerializedName("value") val value: String
) : Parcelable
