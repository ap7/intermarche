package com.intermarche.moninter.data.search

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.search.SuggestionConfig
import com.intermarche.moninter.domain.search.SuggestionType

@Keep
data class SuggestionsRemoteConfig(
    @SerializedName("groups")
    val groups: List<Group>?,
)

@Keep
data class Group(
    @SerializedName("limit")
    val limit: Int?,
    @SerializedName("type")
    val type: SuggestionType,
)

fun SuggestionsRemoteConfig.toSuggestionConfig(): List<SuggestionConfig> {
    return mutableListOf<SuggestionConfig>().apply {
        groups?.forEach {
            add(SuggestionConfig(it.type, it.limit ?: Int.MAX_VALUE))
        }
    }
}
