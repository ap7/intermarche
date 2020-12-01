package com.intermarche.moninter.data.search

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.search.SuggestionConfig
import com.intermarche.moninter.domain.search.SuggestionType


data class SuggestionsRemoteConfig(
        @SerializedName("groups")
        val groups: List<Group>?
)

data class Group(
        @SerializedName("limit")
        val limit: Int?,
        @SerializedName("type")
        val type: SuggestionType
)

fun SuggestionsRemoteConfig.toSuggestionConfig(): List<SuggestionConfig> {
    return mutableListOf<SuggestionConfig>().apply {
        groups?.forEach {
            add(SuggestionConfig(it.type, it.limit ?: Int.MAX_VALUE))
        }
    }
}