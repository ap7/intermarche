package com.intermarche.moninter.data.network.account.util

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.domain.account.GeolocationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeolocationRepositoryImpl(
    private val geolocationApi: GeolocationApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : GeolocationRepository {
    override suspend fun addressAutoComplete(
        addressLine: String,
        country: Account.Country
    ): Result<List<AddressAutoComplete>> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            geolocationApi.getAddressesAutocomplete(addressLine, countryCode = country.code)
        }.mapCatching { suggestions -> suggestions.mapNotNull { it.toAddressAutoComplete() } }
    }

    override suspend fun addressSupplements(
        address: AddressAutoComplete
    ): Result<List<String>> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            geolocationApi.getAddressesSupplements(
                streetNumber = address.streetNumber,
                streetId = address.streetId,
                countryCode = address.country
            )
        }.mapCatching { it.supplements ?: emptyList() }
    }
}
