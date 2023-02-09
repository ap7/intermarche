package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartNotSynced
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.rx2.await

class GetDeliveriesUseCase(
    private val deliveriesRepository: DeliveriesRepository,
    private val userStoreManager: UserStoresManager,
    private val onlinePreferences: OnlinePreferences,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val shoppingCart: ShoppingCart
) {
    @Suppress("TooGenericExceptionThrown", "ThrowsCount")
    suspend fun getDeliveries(): Result<Deliveries> {
        return runSuspendCatching {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
                ?: throw UserNotConnectedException()

            if (onlinePreferences.getAccount()?.isMinimal != false) {
                throw AccountIncompleteException()
            }

            val store = userStoreManager.getStoreOrError().await()

            val cartSnapshot =
                shoppingCartRepository.getCartsSnapshot() ?: throw ShoppingCartNotSynced()

            validateMaximumProductsCount(cartSnapshot)

            deliveriesRepository.getDeliveries(
                customerId = rcId,
                storeId = store.id,
                cartSnapshot = cartSnapshot
            ).map {
                validateDeliveries(it)
                enrichDeliveries(it)
            }.getOrThrow()
        }
    }

    private fun validateMaximumProductsCount(cartSnapshot: CartSnapshot) {
        val itmProductsCount = cartSnapshot.syncedItems.filter { it.catalog == CatalogType.PDV }.size

        val exceed = itmProductsCount - QuantityUpdateUseCase.MAXIMUM_ITM_PRODUCTS_COUNT

        if (exceed > 0) {
            throw MaximumItmProductsCountException(exceed = exceed)
        }
    }

    private fun validateDeliveries(deliveries: Deliveries): Deliveries {
        val deliveryMethods = deliveries.itmDeliveryMethods
        deliveryMethods?.let { itmDeliveryMethods ->
            val minAmount =
                itmDeliveryMethods.deliveryMethods.values.minByOrNull { it.minAmount }?.minAmount
                    ?: throw NoDeliveryOptionsException()
            if (
                !FeatureFlippingConfig.isNewTimeslotsEnabled() &&
                minAmount > shoppingCart.totalPriceItm
            ) {
                throw MinimumOrderAmountNotReachedException(minAmount)
            }
        }
        return deliveries
    }

    private fun enrichDeliveries(deliveries: Deliveries): Deliveries {
        return if (!FeatureFlippingConfig.isNewTimeslotsEnabled()) deliveries
        else deliveries.itmDeliveryMethods?.deliveryMethods?.entries
            ?.map { (accessMode, deliveryMethod) ->
                accessMode to enrichDeliveryMethod(deliveryMethod, deliveries.itmDeliveryMethods.cart.amount)
            }?.toMap()
            ?.let { deliveryMethods ->
                deliveries.copy(
                    itmDeliveryMethods = deliveries.itmDeliveryMethods.copy(
                        deliveryMethods = deliveryMethods
                    )
                )
            } ?: deliveries
    }

    private fun enrichDeliveryMethod(deliveryMethod: DeliveryMethod, amount: Double): DeliveryMethod {
        val error = when {
            deliveryMethod.minAmount > amount ->
                DeliveryMethod.Error.MinimumOrderAmount(
                    minimumOrderAmount = deliveryMethod.minAmount,
                    amount = amount
                )
            deliveryMethod.error != null -> deliveryMethod.error
            deliveryMethod.serviceStatus == DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE ||
                deliveryMethod.daysList.isNullOrEmpty() -> DeliveryMethod.Error.Unavailable
            !deliveryMethod.daysList.any { day ->
                day.timeSlots.any { timeSlot ->
                    timeSlot.status == DeliveryMethod.TimeSlot.Status.AVAILABLE
                }
            } -> DeliveryMethod.Error.Full
            else -> null
        }

        return when {
            error != null -> deliveryMethod.copy(error = error)
            else -> deliveryMethod
        }
    }
}

class MinimumOrderAmountNotReachedException(val minDeliveryAmount: Double) : BusinessException()
class NoDeliveryOptionsException : BusinessException()
class MaximumItmProductsCountException(val exceed: Int) : BusinessException()
class UserNotConnectedException : BusinessException()
class AccountIncompleteException : BusinessException()

fun Deliveries.isNull(): Boolean {
    return itmDeliveryMethods == null && mkpDeliveryMethods == null
}
