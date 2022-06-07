package com.intermarche.moninter.domain.store.storeLocator

interface SearchAddressSuggestionRepository {
    suspend fun getAddressSuggestionsForSearch(search: String): Result<List<String>>
}
