package com.intermarche.moninter.domain.gasstation

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.containsGasStationServices
import com.intermarche.moninter.domain.store.hasGasStation24
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository

class GasStationUseCase(
    private val gasStationRepository: GasStationRepository,
    private val storeLocalRepository: UserLocalStoreRepository,
    private val localPreferences: LocalPreferences,
) {

    fun isPresent(store: Store): Boolean {
        return store.containsGasStationServices()
    }

    /**
     * Return true if the gas station is 24/7, otherwise, false.
     */
    fun getHours(store: Store? = null): Boolean {
        val storeValue = store ?: getCurrentStore() ?: return false

        return storeValue.hasGasStation24()
    }

    suspend fun getPrices(store: Store? = null): Result<GasPricesForStation> {
        val storeValue = store ?: getCurrentStore()
        return if (storeValue == null || !isPresent(storeValue)) {
            Result.failure(NoDataAvailableException())
        } else {
            gasStationRepository.getPrices(storeValue.id)
        }
    }

    suspend fun getStationDetail(store: Store? = null): Result<GasStationDetails> {
        val storeValue = store ?: getCurrentStore()
        return if (storeValue == null || !isPresent(storeValue)) {
            Result.failure(NoDataAvailableException())
        } else {
            gasStationRepository.getGasStationDetail(storeValue.id)
        }
    }

    suspend fun getSortedPrices(): Result<GasPricesForStation> {
        return getPrices(null).map {
            val order = getPersonalizedOrder()
            val sortedList = it.gasPrices?.sortedBy {
                val index = order.indexOf(it.type)
                if (index == -1) Int.MAX_VALUE else index
            }
            GasPricesForStation(it.lastPriceUpdate, sortedList)
        }
    }

    fun getPersonalizedOrder(): List<GasPrice.Type> {
        val order = localPreferences.getGasPricesOrder()
        return order.ifEmpty {
            GasPrice.Type.values().toList()
                .filter { it != GasPrice.Type.UNKNOWN }
        }
    }

    fun savePersonalizedOrder(order: List<GasPrice.Type>) {
        localPreferences.setGasPricesOrder(order)
    }

    private fun getCurrentStore(): Store? {
        return storeLocalRepository.getLocalStore()
    }
}
