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
    private val fallback: SearchAddressSuggestionRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SearchAddressSuggestionRepository {

    private var isDqeInError = false

    override suspend fun getAddressSuggestionsForSearch(search: String):
        Result<List<StoreAutoCompleteAddress>> =
        withContext(backgroundDispatcher) {
            if (isDqeInError) {
                fallback.getAddressSuggestionsForSearch(search)
            } else {
                geolocationRepository.searchAddress(search, defaultCountry.code)
                    .recoverCatching { error ->
                        if (error.isDqeServiceInError()) {
                            isDqeInError = true
                            getAddressSuggestionsForSearch(search).getOrThrow()
                        } else {
                            throw error
                        }
                    }
            }
        }
}
