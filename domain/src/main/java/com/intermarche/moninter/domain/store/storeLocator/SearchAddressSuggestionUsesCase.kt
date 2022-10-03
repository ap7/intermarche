package com.intermarche.moninter.domain.store.storeLocator

import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress

class SearchAddressSuggestionUsesCase(private val repository: SearchAddressSuggestionRepository) {
    suspend fun getAddressSuggestionsForSearch(search: String): Result<List<StoreAutoCompleteAddress>> =
        repository.getAddressSuggestionsForSearch(search)
}
