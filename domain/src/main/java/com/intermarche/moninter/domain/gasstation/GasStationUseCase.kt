package com.intermarche.moninter.domain.gasstation

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single

private const val SERVICE_CODE_ESSENCE = "ess"
private const val SERVICE_CODE_ESSENCE_24_7 = "ess24"


class GasStationUseCase(
        private val gasStationRepository: GasStationRepository,
        private val storeLocalRepository: UserLocalStoreRepository,
        private val localPreferences: LocalPreferences) {

    fun isPresent(store: Store): Boolean {
        return FeatureFlippingConfig.isFicheCarburantEnabled()
                && store.services.any {
                    it.serviceCode == SERVICE_CODE_ESSENCE_24_7
                    || it.serviceCode == SERVICE_CODE_ESSENCE
                }
    }

    /**
     * Return true if the gas station is 24/7, otherwise, false.
     */
    fun getHours(store: Store? = null): Boolean {
        val storeValue = store ?: getCurrentStore()?: return false

        return storeValue.services.any { it.serviceCode == SERVICE_CODE_ESSENCE_24_7 }
    }

    fun getPrices(store: Store? = null): Single<List<GasPrice>> {
        val storeValue = store ?: getCurrentStore()
        if (storeValue == null ||!isPresent(storeValue)) {
            return Single.error(NoDataAvailableException())
        } else {
            return gasStationRepository.getPrices(storeValue.id)
        }
    }

    fun getSortedPrices(): Single<List<GasPrice>> {
        return getPrices(null).map { prices ->
            val order = getPersonalizedOrder()
            prices.sortedBy {
                val index = order.indexOf(it.type)
                if (index == -1) Int.MAX_VALUE else index
            }
        }
    }

    fun getPersonalizedOrder(): List<GasPrice.Type> {
        val order = localPreferences.getGasPricesOrder()
        return if (order.isNotEmpty()) order else GasPrice.Type.values().toList().filter { it != GasPrice.Type.UNKNOWN }
    }

    fun savePersonalizedOrder(order: List<GasPrice.Type>) {
        localPreferences.setGasPricesOrder(order)
    }

    private fun getCurrentStore(): Store? {
        return storeLocalRepository.getLocalStore()
    }
}
