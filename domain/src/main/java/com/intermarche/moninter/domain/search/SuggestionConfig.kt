package com.intermarche.moninter.domain.search

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class SuggestionConfig(val type: SuggestionType, val limit: Int)

@Keep
enum class SuggestionType {
    @SerializedName("suggestion")
    SUGGESTION,

    @SerializedName("shelf")
    SHELF,

    @SerializedName("product")
    PRODUCT,
}
