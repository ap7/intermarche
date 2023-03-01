package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartNotSynced
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.checkout.deliveries.DeliveriesConflictFoundException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.rx2.await
@Suppress("LongParameterList")
class GetDeliveriesUseCase(
    private val deliveriesRepository: DeliveriesRepository,
    private val userStoreManager: UserStoresManager,
    private val onlinePreferences: OnlinePreferences,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val userAddressesRepository: UserAddressesRepository,
    private val localStoreRepository: UserLocalStoreRepository,
    private val geolocationRepository: GeolocationRepository,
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
            ).map { enrichDeliveries(it) }
                .recoverCatching { throwable ->
                    throw if (throwable is DeliveriesConflictFoundException) {
                        DeliveriesConflictFoundException(
                            deliveries = enrichDeliveries(throwable.deliveries),
                            errorBody = throwable.errorBody,
                            throwable = throwable.cause ?: throwable,
                            message = throwable.message ?: ""
                        )
                    } else throwable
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

    private suspend fun enrichDeliveries(deliveries: Deliveries): Deliveries {
        return if (!FeatureFlippingConfig.isNewTimeslotsEnabled())
            validateDeliveries(deliveries)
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

    private suspend fun enrichDeliveryMethod(deliveryMethod: DeliveryMethod, amount: Double): DeliveryMethod {
        val error = when {
            deliveryMethod.minAmount > amount ->
                DeliveryMethod.Error.MinimumOrderAmount(
                    minimumOrderAmount = deliveryMethod.minAmount,
                    amount = amount
                )
            deliveryMethod.error != null -> deliveryMethod.error
            deliveryMethod.serviceStatus == DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE ||
                deliveryMethod.days.isNullOrEmpty() -> DeliveryMethod.Error.Unavailable
            !deliveryMethod.days.any { day ->
                day.timeSlots.any { timeSlot -> timeSlot.available }
            } -> DeliveryMethod.Error.Full
            else -> null
        }

        return when {
            error != null -> deliveryMethod.copy(error = error)
            deliveryMethod.accessMode == Store.AccessMode.SHIPPING -> setShippingAddress(deliveryMethod)
            else -> deliveryMethod.copy(
                pickupAddress = localStoreRepository.getLocalStore()?.address
            )
        }
    }

    private suspend fun setShippingAddress(shippingMethod: DeliveryMethod): DeliveryMethod {
        var error: DeliveryMethod.Error? = null
        val shippingAddress: UserAddress? = runSuspendCatching {
            userAddressesRepository.getUserAddresses(fromCheckout = true).await().shippingAddresses.firstOrNull()
        }.onFailure {
            error = DeliveryMethod.Error.Unavailable
        }.getOrNull()

        when {
            error != null -> {}
            shippingAddress == null -> error = DeliveryMethod.Error.NoShippingAddress
            shippingMethod.serviceStatus == DeliveryMethod.ServiceStatus.IS_NOT_SERVED ->
                error = DeliveryMethod.Error.ShippingAddressNotServed
            !shippingAddress.addressInfo.isValid -> {
                geolocationRepository.addressAutoComplete(
                    shippingAddress.asAutocompleteInput(),
                    defaultCountry
                ).getOrNull()?.let { suggestions ->
                    error = DeliveryMethod.Error.AddressNeedsRectification(
                        suggestions = suggestions
                    )
                }
            }
        }

        return shippingMethod.copy(
            shippingAddress = shippingAddress,
            error = error
        )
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
