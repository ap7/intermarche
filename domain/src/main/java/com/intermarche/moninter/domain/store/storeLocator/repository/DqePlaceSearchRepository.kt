package com.intermarche.moninter.domain.store.storeLocator.repository

import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.storeLocator.StoreSearchAddressRepository
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress

class DqePlaceSearchRepository(
    private val geolocationRepository: GeolocationRepository
) : StoreSearchAddressRepository {

    override suspend fun enhanceAddress(baseAddress: StoreAutoCompleteAddress):
        Result<StoreAutoCompleteAddress> =
        geolocationRepository.getLocationForAddress(baseAddress)

    override suspend fun reverseAddressForLocation(position: LatLon):
        Result<StoreAutoCompleteAddress?> = Result.success(null)
}
