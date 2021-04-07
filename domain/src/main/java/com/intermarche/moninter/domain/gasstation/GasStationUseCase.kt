package com.intermarche.moninter.domain.gasstation

import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.store.Store
import io.reactivex.Single

private const val SERVICE_CODE_ESSENCE = "ess"
private const val SERVICE_CODE_ESSENCE_24_7 = "ess24"


class GasStationUseCase(private val gasStationRepository: GasStationRepository) {

    fun isPresent(store: Store): Boolean {
        return store.services.any {
            it.serviceCode == SERVICE_CODE_ESSENCE_24_7
            || it.serviceCode == SERVICE_CODE_ESSENCE }
    }
    /**
     * Return true if the gas station is 24/7, otherwise, false.
     */
    fun getHours(store: Store): Boolean {
        return store.services.any { it.serviceCode == SERVICE_CODE_ESSENCE_24_7 }
    }

    fun getPrices(store: Store): Single<List<GasPrice>> {
        if (!isPresent(store)) {
            return Single.error(NoDataAvailableException())
        }
        return gasStationRepository.getPrices(store.id)
    }
}
