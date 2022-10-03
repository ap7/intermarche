package com.intermarche.moninter.domain.store.storeLocator.repository

import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.domain.store.storeLocator.SearchAddressSuggestionRepository
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DqeSearchAddressSuggestionRepository(
    private val geolocationRepository: GeolocationRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SearchAddressSuggestionRepository {

    override suspend fun getAddressSuggestionsForSearch(search: String):
        Result<List<StoreAutoCompleteAddress>> =
        withContext(backgroundDispatcher) {
            geolocationRepository.searchAddress(search, defaultCountry.code)
        }
}
