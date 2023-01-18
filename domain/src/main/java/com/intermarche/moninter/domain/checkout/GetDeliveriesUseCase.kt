package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartNotSynced
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.rx2.await
import kotlinx.parcelize.Parcelize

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
            ).map { validateCart(it) }
                .getOrThrow()
        }
    }

    private fun validateMaximumProductsCount(cartSnapshot: CartSnapshot) {
        val itmProductsCount = cartSnapshot.syncedItems.filter { it.catalog == CatalogType.PDV }.size

        val exceed = itmProductsCount - QuantityUpdateUseCase.MAXIMUM_ITM_PRODUCTS_COUNT

        if (exceed > 0) {
            throw MaximumItmProductsCountException(exceed = exceed)
        }
    }

    private fun validateCart(deliveries: Deliveries): Deliveries {
        val deliveryMethods = deliveries.itmDeliveryMethods
        deliveryMethods?.let { itmDeliveryMethods ->
            val minAmount =
                itmDeliveryMethods.deliveryMethods.values.minByOrNull { it.minAmount }?.minAmount
                    ?: throw NoDeliveryOptionsException()
            if (minAmount > shoppingCart.totalPriceItm) {
                throw MinimumOrderAmountNotReachedException(minAmount)
            }
        }
        return deliveries
    }

    @Parcelize
    data class Deliveries(
        val amount: Double,
        val itemsCount: Int,
        val valuations: SynchronizedItems.Valorization?,
        val itmDeliveryMethods: DeliveryMethods? = null,
        val mkpDeliveryMethods: Map<CartSeller, List<Package>>? = null,
        val defaultPaymentTypes: List<Type>? = null,
        val conflict: CheckoutConflicts?
    ) : Parcelable

    class MinimumOrderAmountNotReachedException(val minDeliveryAmount: Double) : BusinessException()
    class NoDeliveryOptionsException : BusinessException()
}

class MaximumItmProductsCountException(val exceed: Int) : BusinessException()
class UserNotConnectedException : BusinessException()
class AccountIncompleteException : BusinessException()

fun Deliveries.isNull(): Boolean {
    return itmDeliveryMethods == null && mkpDeliveryMethods == null
}
