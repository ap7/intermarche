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
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.checkout.deliveries.DeliveriesConflictFoundException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.recoverSuspendCatching
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.rx2.await
import kotlin.contracts.ExperimentalContracts

@Suppress("LongParameterList")
class GetDeliveriesUseCase(
    private val deliveriesRepository: DeliveriesRepository,
    private val userStoreManager: UserStoresManager,
    private val onlinePreferences: OnlinePreferences,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val userAddressesRepository: UserAddressesRepository,
    private val localStoreRepository: UserLocalStoreRepository,
    private val geolocationRepository: GeolocationRepository,
) {
    @OptIn(ExperimentalContracts::class)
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

            if (cartSnapshot.syncedItems.isEmpty()) throw EmptyCartException()

            validateMaximumProductsCount(cartSnapshot)

            deliveriesRepository.getDeliveries(
                customerId = rcId,
                storeId = store.id,
                cartSnapshot = cartSnapshot,
            ).recoverSuspendCatching { recoverConflictErrors(it).getOrThrow() }
                .map { enrichDeliveries(it) }
                .getOrThrow()
        }
    }

    private suspend fun recoverConflictErrors(error: Throwable): Result<Deliveries> {
        return (error as? DeliveriesConflictFoundException)?.deliveries?.conflict?.let { conflict ->
            when {
                conflict.isCommonError -> Result.success(error.deliveries)
                !conflict.servicePromoUnavailable.isNullOrEmpty() ->
                    Result.failure(
                        ServicePromoUnavailableException(
                            deliveries = enrichDeliveries(error.deliveries),
                            errorBody = error.errorBody,
                            throwable = error.cause ?: error,
                            message = error.message ?: "",
                        ),
                    )
                conflict.invalidAdvantagesProducts.isNotEmpty() -> Result.failure(
                    InvalidAdvantageException(
                        deliveries = enrichDeliveries(error.deliveries),
                        errorBody = error.errorBody,
                        throwable = error.cause ?: error,
                        message = error.message ?: "",
                    ),
                )
                else -> Result.failure(error)
            }
        } ?: Result.failure(error)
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
                minAmount > itmDeliveryMethods.cart.amount
            ) {
                throw MinimumOrderAmountNotReachedException(minAmount)
            }
        }
        return deliveries
    }

    private suspend fun enrichDeliveries(deliveries: Deliveries): Deliveries {
        return if (!FeatureFlippingConfig.isNewTimeslotsEnabled()) {
            validateDeliveries(deliveries)
        } else {
            deliveries.itmDeliveryMethods?.deliveryMethods?.entries
                ?.map { (accessMode, deliveryMethod) ->
                    accessMode to enrichDeliveryMethod(deliveryMethod, deliveries.itmDeliveryMethods.cart)
                }?.toMap()
                ?.let { deliveryMethods ->
                    deliveries.copy(
                        itmDeliveryMethods = deliveries.itmDeliveryMethods.copy(
                            deliveryMethods = deliveryMethods,
                        ),
                    )
                } ?: deliveries
        }
    }

    private suspend fun enrichDeliveryMethod(
        deliveryMethod: DeliveryMethod,
        itmCart: SynchronizedItems.Cart,
    ): DeliveryMethod {
        val error = when {
            deliveryMethod.minAmount > itmCart.amount ->
                DeliveryMethod.Error.MinimumOrderAmount(
                    minimumOrderAmount = deliveryMethod.minAmount,
                    amount = itmCart.amount,
                )
            deliveryMethod.error != null -> deliveryMethod.error
            deliveryMethod.serviceStatus == DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE ||
                deliveryMethod.days.isNullOrEmpty() -> DeliveryMethod.Error.Unavailable
            !deliveryMethod.days.any { day ->
                day.timeSlots.any { timeSlot -> timeSlot.available }
            } -> DeliveryMethod.Error.Full
            deliveryMethod.accessMode == Store.AccessMode.DRIVE24 ->
                buildCumbersomeProductsError(itmCart)
            else -> null
        }

        return when {
            error != null -> deliveryMethod.copy(error = error)
            deliveryMethod.accessMode == Store.AccessMode.SHIPPING -> setShippingAddress(deliveryMethod)
            else -> deliveryMethod.copy(
                pickupAddress = localStoreRepository.getLocalStore()?.address,
            )
        }
    }

    private fun buildCumbersomeProductsError(
        itmCart: SynchronizedItems.Cart,
    ): DeliveryMethod.Error? {
        return itmCart.items.filter { it.product.isCumbersome }.takeIf { it.isNotEmpty() }
            ?.let { cumbersomeProducts ->
                DeliveryMethod.Error.CumbersomeProducts(cumbersomeProducts)
            }
    }

    private suspend fun setShippingAddress(shippingMethod: DeliveryMethod): DeliveryMethod {
        var error: DeliveryMethod.Error? = null

        var shippingAddress: UserAddress? = runSuspendCatching {
            userAddressesRepository.getUserAddresses(fromCheckout = true)
                .await().shippingAddresses.firstOrNull()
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
                    defaultCountry,
                ).getOrNull()?.let { suggestions ->
                    error = DeliveryMethod.Error.AddressNeedsRectification(
                        suggestions = suggestions,
                    )
                }
            }
        }

        return shippingMethod.copy(
            shippingAddress = shippingAddress,
            error = error,
        )
    }
}

class EmptyCartException : BusinessException()
class MinimumOrderAmountNotReachedException(val minDeliveryAmount: Double) : BusinessException()
class NoDeliveryOptionsException : BusinessException()
class MaximumItmProductsCountException(val exceed: Int) : BusinessException()
class UserNotConnectedException : BusinessException()
class AccountIncompleteException : BusinessException()
class InvalidAdvantageException(
    deliveries: Deliveries,
    errorBody: String?,
    throwable: Throwable,
    message: String,
) : DeliveriesConflictFoundException(deliveries, errorBody, throwable, message)
class ServicePromoUnavailableException(
    deliveries: Deliveries,
    errorBody: String?,
    throwable: Throwable,
    message: String,
) : DeliveriesConflictFoundException(deliveries, errorBody, throwable, message)

fun Deliveries.isNull(): Boolean {
    return itmDeliveryMethods == null && mkpDeliveries == null
}
