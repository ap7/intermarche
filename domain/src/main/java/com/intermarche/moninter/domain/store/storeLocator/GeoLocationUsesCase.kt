package com.intermarche.moninter.domain.store.storeLocator

import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.utils.LocationSource
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class GeoLocationUsesCase(
    private val placeSearch: PlaceSearch,
    private val locationSource: LocationSource
) {

    suspend fun getCurrentUserAddress(): Result<PlaceSearch.Address?> =
        locationSource.getCurrentLocation().mapCatching {
            it?.let {
                placeSearch.reverseAddressForLocation(it)
            }
        }

    fun getAddressForLocation(position: LatLon): Result<PlaceSearch.Address?> =
        kotlin.runCatching {
            placeSearch.reverseAddressForLocation(position)
        }

    suspend fun getLocationForAddress(rawAddress: String): Result<PlaceSearch.Address?> =
        suspendCoroutine {
            it.resume(
                runCatching {
                    placeSearch.decodeAddressByText(rawAddress)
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
                        }
                }
            )
        }
}
