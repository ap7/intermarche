package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.AddressSupplement
import com.intermarche.moninter.domain.account.address.SupplementScope
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress

interface GeolocationRepository {

    suspend fun addressAutoComplete(
        addressLine: String,
        country: Account.Country,
    ): Result<List<AddressAutoComplete>>

    suspend fun searchAddress(
        addressLine: String,
        countryCode: String,
    ): Result<List<StoreAutoCompleteAddress>>

    suspend fun addressSupplements(
        address: AddressAutoComplete,
        scope: SupplementScope,
    ): Result<AddressSupplement>

    suspend fun getLocationForAddress(
        address: StoreAutoCompleteAddress,
        scope: SupplementScope,
    ): Result<StoreAutoCompleteAddress>
}
