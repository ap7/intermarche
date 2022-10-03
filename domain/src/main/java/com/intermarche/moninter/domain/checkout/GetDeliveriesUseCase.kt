package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartNotSynced
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.getMkpPackages
import com.intermarche.moninter.domain.cart.getTimeSlots
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.UserStoresManager
import kotlinx.coroutines.rx2.await
import kotlinx.parcelize.Parcelize

class GetDeliveriesUseCase(
    private val deliveriesRepository: DeliveriesRepository,
    private val userStoreManager: UserStoresManager,
    private val onlinePreferences: OnlinePreferences,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val shoppingCart: ShoppingCart
) {
    @Suppress("TooGenericExceptionThrown")
    suspend fun getDeliveries(): Result<Deliveries> {
        return kotlin.runCatching {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
                ?: throw Throwable("no account found")
            val store = userStoreManager.getStoreOrError().await()
            val cartSnapshot = shoppingCartRepository.getElementsForSync(true).await()
                .snapshot ?: throw ShoppingCartNotSynced()

            deliveriesRepository.getDeliveries(
                customerId = rcId,
                storeId = store.id,
                cartSnapshot = cartSnapshot
            ).map { filledSynchronizedItems ->
                validateCart(
                    Deliveries(
                        itmDeliveryMethods = filledSynchronizedItems.getTimeSlots(),
                        mkpDeliveryMethods = filledSynchronizedItems.getMkpPackages(),
                        defaultPaymentTypes = filledSynchronizedItems.defaultPayments
                    )
                )
            }.getOrThrow()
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
        val itmDeliveryMethods: DeliveryMethods? = null,
        val mkpDeliveryMethods: Map<CartSeller, List<Package>>? = null,
        val defaultPaymentTypes: List<Type>? = null
    ) : Parcelable

    class MinimumOrderAmountNotReachedException(val minDeliveryAmount: Double) : BusinessException()
    class NoDeliveryOptionsException : BusinessException()
}

fun Deliveries.isNull(): Boolean {
    return itmDeliveryMethods == null && mkpDeliveryMethods == null
}
