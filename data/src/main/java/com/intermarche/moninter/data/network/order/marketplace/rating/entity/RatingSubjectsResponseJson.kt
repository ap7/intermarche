package com.intermarche.moninter.data.network.order.marketplace.rating.entity

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class RatingSubjectsResponseJson(
    @SerializedName("ratingSubjects") val ratingSubjects: List<RatingSubjectJson>?,
) {
    @Keep
    data class RatingSubjectJson(
        @SerializedName("code") val code: String,
        @SerializedName("label") val label: String,
        @SerializedName("type") val type: RatingSubjectTypeJson,
    ) {
        @Keep
        enum class RatingSubjectTypeJson {
            BOOLEAN, GRADE
        }
    }
}
