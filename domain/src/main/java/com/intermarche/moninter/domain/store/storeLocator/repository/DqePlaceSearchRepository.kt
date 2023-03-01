package com.intermarche.moninter.domain.store.storeLocator.repository

import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.address.SupplementScope
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.storeLocator.StoreSearchAddressRepository
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress

class DqePlaceSearchRepository(
    private val geolocationRepository: GeolocationRepository,
    private val fallbackRepository: StoreSearchAddressRepository
) : StoreSearchAddressRepository {

    private var isDqeInError = false

    override suspend fun enhanceAddress(
        baseAddress: StoreAutoCompleteAddress,
        scope: SupplementScope
    ):
        Result<StoreAutoCompleteAddress> = if (isDqeInError) {
        fallbackRepository.enhanceAddress(baseAddress, scope)
    } else {
        geolocationRepository.getLocationForAddress(baseAddress, scope).recoverCatching { error ->
            if (error.isDqeServiceInError()) {
                isDqeInError = true
                enhanceAddress(baseAddress, scope).getOrThrow()
            } else {
                throw error
            }
        }
    }

    override suspend fun reverseAddressForLocation(position: LatLon):
        Result<StoreAutoCompleteAddress?> =
        fallbackRepository.reverseAddressForLocation(position = position)
}

internal fun Throwable.isDqeServiceInError() = when (this) {
    is BusinessException, is UnavailableServiceException,
    is BadRequestException, is ServiceNotFoundException -> true
    else -> false
}
