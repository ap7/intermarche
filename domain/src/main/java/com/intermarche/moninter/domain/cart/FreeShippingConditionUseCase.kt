package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import kotlinx.coroutines.rx2.awaitFirst

class FreeShippingConditionUseCase(
    private val shoppingCart: ShoppingCart,
    private val storeRepository: StoreRepository,
    private val storesManager: UserStoresManager,
    private val remoteParamsRepository: RemoteParamsRepository
) {
    companion object {
        private const val remainingAmountMaxDiff = 30.0
    }

    private suspend fun getNextLADTimeSlot(): NextTimeSlot? {
        val status = storesManager.observeStoreStatus()
            .distinctUntilChanged()
            .awaitFirst()
        return (status as? StorePresent)?.let {
            storeRepository.getNextTimeSlot(status.store.id).getOrNull()
                ?.firstOrNull { it.accessMode == Store.AccessMode.SHIPPING }
        }
    }

    suspend fun getAmountRemainingForFreeShipping(): Double? {
        if (shoppingCart.isItmSellerPresent()) {
            getNextLADTimeSlot()?.freeDeliveryThresholdAmount?.let {
                val diff = it - shoppingCart.totalPriceItm
                val maxDiff = remoteParamsRepository.getCartFreeDeliveryThresholdDiff()
                    ?: remainingAmountMaxDiff

                if (diff > 0 && diff <= maxDiff) {
                    return diff
                }
            }
        }

        return null
    }

    suspend fun isShippingOffered(): Boolean {
        return getNextLADTimeSlot()?.let {
            it.firstOrderFreeDelivery &&
                it.freeDeliveryThresholdAmount != null &&
                it.freeDeliveryThresholdAmount < shoppingCart.totalPriceItm
        } ?: false
    }
}
