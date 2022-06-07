package com.intermarche.moninter.domain.store.storeLocator

class SearchAddressSuggestionUsesCase(private val repository: SearchAddressSuggestionRepository) {
    suspend fun getAddressSuggestionsForSearch(search: String): Result<List<String>> =
        repository.getAddressSuggestionsForSearch(search)
}
