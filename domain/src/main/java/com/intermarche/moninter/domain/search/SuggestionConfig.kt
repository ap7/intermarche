package com.intermarche.moninter.domain.search

import com.google.gson.annotations.SerializedName

data class SuggestionConfig(val type: SuggestionType, val limit: Int)

enum class SuggestionType {
    @SerializedName("suggestion")
    SUGGESTION,

    @SerializedName("shelf")
    SHELF,

    @SerializedName("product")
    PRODUCT
}
