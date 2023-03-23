package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.rx2.awaitFirst

class FreeShippingConditionUseCase(
    private val shoppingCart: ShoppingCart,
    private val storeRepository: StoreRepository,
    private val storesManager: UserStoresManager,
    private val remoteParamsRepository: RemoteParamsRepository
) {
    companion object {
        private const val REMAINING_AMOUNT_MAX_DIFF = 30.0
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
                    ?: REMAINING_AMOUNT_MAX_DIFF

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

    @Suppress("ComplexCondition")
    suspend fun getThresholdForFreeShipping(
        shippingDeliveryMethod: DeliveryMethod
    ): Double? {
        return if (allTimeslotsFree(shippingDeliveryMethod)) {
            0.0
        } else {
            getNextLADTimeSlot()?.freeDeliveryThresholdAmount?.let { threshold ->
                val diff = threshold - shoppingCart.totalPriceItm
                val maxDiff = remoteParamsRepository.getCartFreeDeliveryThresholdDiff()
                    ?: REMAINING_AMOUNT_MAX_DIFF
                threshold.takeIf { diff > 0 && diff <= maxDiff }
            }
        }
    }

    private fun allTimeslotsFree(shippingDeliveryMethod: DeliveryMethod): Boolean {
        return if (FeatureFlippingConfig.isNewTimeslotsEnabled()) {
            shippingDeliveryMethod.days.flatMap { it.timeSlots }
                .filter { it.available }
                .all { it.deliveryCosts.firstOrNull()?.let { it.totalCost == 0.0 } ?: true }
        } else {
            shippingDeliveryMethod.locationFees == 0.0 &&
                shippingDeliveryMethod.volumeFees == 0.0 &&
                shippingDeliveryMethod.availableTimeslots().all { it.freeShipping || it.fees == 0.0 }
        }
    }

    suspend fun getFirstDeliveryOfferedThresholdAmount(): Double? {
        return getNextLADTimeSlot()?.let { nextTimeSlot ->
            nextTimeSlot.freeDeliveryThresholdAmount?.takeIf { nextTimeSlot.firstOrderFreeDelivery }
        }
    }
}
