package com.intermarche.moninter.data.network.account.util

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.SupplementScope
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress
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

    override suspend fun searchAddress(
        addressLine: String,
        countryCode: String
    ): Result<List<StoreAutoCompleteAddress>> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            geolocationApi.searchAddresses(addressLine, countryCode = countryCode)
        }.mapCatching { suggestions ->
            suggestions.mapNotNull { it.toStoreStoreAutoCompleteAddress() }
        }
    }

    override suspend fun addressSupplements(
        address: AddressAutoComplete,
        scope: SupplementScope
    ): Result<List<String>> = getAddressesSupplements(
        streetNumber = address.streetNumber,
        streetId = address.streetId,
        countryCode = address.country,
        scope = scope
    ) {
        it.supplements ?: emptyList()
    }

    override suspend fun getLocationForAddress(
        address: StoreAutoCompleteAddress,
        scope: SupplementScope
    ):
        Result<StoreAutoCompleteAddress> = getAddressesSupplements(
        streetNumber = address.streetNumber,
        streetId = address.identifier!!,
        countryCode = defaultCountry.code,
        scope = scope
    ) { addressSupplementJson ->
        if (addressSupplementJson.longitude != null && addressSupplementJson.latitude != null) {
            val latLon = LatLon(
                latitude = addressSupplementJson.latitude,
                longitude = addressSupplementJson.longitude
            )
            address.copy(latLon = latLon)
        } else {
            address
        }
    }

    private suspend fun <T> getAddressesSupplements(
        streetNumber: String?,
        streetId: String,
        countryCode: String,
        scope: SupplementScope,
        mapper: (AddressSupplementJson) -> T
    ): Result<T> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            geolocationApi.getAddressesSupplements(
                streetNumber = streetNumber,
                streetId = streetId,
                countryCode = countryCode,
                scope = scope.name
            )
        }.mapCatching { mapper.invoke(it) }
    }
}
