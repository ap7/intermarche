package com.intermarche.moninter.domain.store.storeLocator

import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress

interface SearchAddressSuggestionRepository {
    suspend fun getAddressSuggestionsForSearch(search: String):
        Result<List<StoreAutoCompleteAddress>>
}
