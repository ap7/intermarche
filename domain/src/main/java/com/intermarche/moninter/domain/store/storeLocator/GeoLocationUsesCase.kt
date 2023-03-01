package com.intermarche.moninter.domain.store.storeLocator

import com.intermarche.moninter.domain.account.address.SupplementScope
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress
import com.intermarche.moninter.domain.utils.LocationSource

class GeoLocationUsesCase(
    private val repository: StoreSearchAddressRepository,
    private val locationSource: LocationSource
) {

    suspend fun getCurrentUserAddress(): Result<StoreAutoCompleteAddress?> =
        locationSource.getCurrentLocation().mapCatching {
            it?.let {
                repository.reverseAddressForLocation(it).getOrNull() ?: StoreAutoCompleteAddress(
                    latLon = it
                )
            }
        }

    suspend fun completeAddress(baseAddress: StoreAutoCompleteAddress, scope: SupplementScope):
        Result<StoreAutoCompleteAddress> =
        repository.enhanceAddress(baseAddress, scope)
}
