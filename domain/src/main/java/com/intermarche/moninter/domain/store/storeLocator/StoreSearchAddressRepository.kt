package com.intermarche.moninter.domain.store.storeLocator

import com.intermarche.moninter.domain.account.address.SupplementScope
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress

interface StoreSearchAddressRepository {
    suspend fun enhanceAddress(baseAddress: StoreAutoCompleteAddress, scope: SupplementScope):
        Result<StoreAutoCompleteAddress>

    suspend fun reverseAddressForLocation(position: LatLon): Result<StoreAutoCompleteAddress?>
}
