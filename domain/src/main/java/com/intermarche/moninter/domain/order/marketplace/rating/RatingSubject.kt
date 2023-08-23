package com.intermarche.moninter.domain.order.marketplace.rating

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class RatingSubject(
    val code: String,
    val label: String,
    val type: UiType,
) {
    @Keep
    enum class UiType {
        RADIO_BUTTON, RATING
    }
}

@Keep
data class RatingToSend(
    @SerializedName("grade") val globalRating: Int,
    @SerializedName("ratings") val formList: List<FormResponse>,
) {
    @Keep
    data class FormResponse(
        @SerializedName("code") val code: String,
        @SerializedName("response") val response: String,
    )
}
