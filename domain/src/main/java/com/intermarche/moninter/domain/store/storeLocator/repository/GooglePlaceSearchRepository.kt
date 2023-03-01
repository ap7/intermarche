package com.intermarche.moninter.domain.store.storeLocator.repository

import com.intermarche.moninter.domain.account.address.SupplementScope
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.store.storeLocator.StoreSearchAddressRepository
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress
import com.intermarche.moninter.domain.store.storeLocator.data.toStoreAutoCompleteAddress
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class GooglePlaceSearchRepository(
    private val placeSearch: PlaceSearch
) : StoreSearchAddressRepository {

    override suspend fun reverseAddressForLocation(position: LatLon): Result<StoreAutoCompleteAddress?> =
        suspendCoroutine {
            it.resume(
                getAddressForLocation(position).mapCatching { address ->
                    address?.toStoreAutoCompleteAddress()
                }
            )
        }

    override suspend fun enhanceAddress(
        baseAddress: StoreAutoCompleteAddress,
        scope: SupplementScope
    ):
        Result<StoreAutoCompleteAddress> =
        suspendCoroutine {
            it.resume(
                runCatching {
                    placeSearch.decodeAddressByText(baseAddress.name)
                        ?.let { resolvedAddress ->
                            if (resolvedAddress.hasValidZipCodeAndCity()) {
                                resolvedAddress
                            } else {
                                // fallback to try to complete missing zipCode
                                resolvedAddress.latLon?.let { latLon ->
                                    getAddressForLocation(latLon).getOrNull()
                                        ?.takeIf { address -> address.hasValidZipCodeAndCity() }
                                        ?.let { validAddress ->
                                            resolvedAddress.copy(
                                                city = validAddress.city,
                                                zipCode = validAddress.zipCode
                                            )
                                        } ?: resolvedAddress
                                } ?: resolvedAddress
                            }
                        }?.toStoreAutoCompleteAddress() ?: baseAddress
                }
            )
        }

    private fun getAddressForLocation(position: LatLon): Result<PlaceSearch.Address?> =
        kotlin.runCatching {
            placeSearch.reverseAddressForLocation(position)
        }
}
