package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.getMkpPackages
import com.intermarche.moninter.domain.cart.getTimeSlots
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.newcheckout.DeliveriesRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import kotlinx.android.parcel.Parcelize

class GetDeliveriesUseCase(
        private val deliveryMethodsRepository: DeliveryMethodsRepository,
        private val deliveriesRepository: DeliveriesRepository,
        private val shoppingCart: ShoppingCart
) {
    fun getDeliveries(storeId: String): Single<Deliveries> {
        val observable = if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            deliveriesRepository.getDeliveries(storeId).map { filledSynchronizedItems ->
                Deliveries(itmDeliveryMethods = filledSynchronizedItems.getTimeSlots(),
                           mkpDeliveryMethods = filledSynchronizedItems.getMkpPackages(),
                           defaultPaymentTypes = filledSynchronizedItems.defaultPayments)
            }
        } else {
            deliveryMethodsRepository.getDeliveryMethods(storeId)
                    .map { itmDeliveryMethods -> Deliveries(itmDeliveryMethods = itmDeliveryMethods) }
        }
        return observable.map { validateCart(it, null) }
    }

    fun retryStepOne(
            itemsToDelete: List<ShoppingCart.Item> = emptyList(),
            accessMode: Store.AccessMode? = null): Single<Deliveries> {
        return shoppingCart.retryStepOne(itemsToDelete).firstOrError().map { validateCart(it, accessMode) }
    }

    private fun validateCart(deliveries: Deliveries, accessMode: Store.AccessMode?): Deliveries {
        val deliveryMethods = deliveries.itmDeliveryMethods
        deliveryMethods?.let { deliveryMethods ->
            checkPaymentOptions(deliveryMethods)
            val minAmount = deliveryMethods.deliveryMethods.values.minBy { it.minAmount }?.minAmount
                    ?: throw NoDeliveryOptionsException()
            if (minAmount > shoppingCart.totalPriceItm) {
                throw MinimumOrderAmountNotReachedException(minAmount)
            }

            if (accessMode != null) {
                if (deliveryMethods.deliveryMethods.containsKey(accessMode)) {
                    deliveryMethods.deliveryMethods[accessMode]?.minAmount?.let {
                        if (it > shoppingCart.totalPriceItm) {
                            throw MinModeOrderAmountException(it)
                        }
                    }
                }
            }
        }
        return deliveries
    }

    private fun checkPaymentOptions(deliveryMethods: DeliveryMethods) {
        val paymentsOptions = deliveryMethods.deliveryMethods.values.flatMap { it.paymentsList }
        if (paymentsOptions.all { it.type == DeliveryMethod.PaymentOption.Type.ONLINE && it.isBlockingOrderAmount }) {
            paymentsOptions.maxBy {
                it.maxOrderAmount
            }?.maxOrderAmount?.let {
                if (shoppingCart.totalPriceItm > it && FeatureFlippingConfig.isMaxPaymentReachedEnabled()) throw StorePaimentOnlineOnlyMaxReachedException(it)
            }
        }
    }

    @Parcelize
    data class Deliveries(val itmDeliveryMethods: DeliveryMethods? = null,
                          val mkpDeliveryMethods: Map<CartSeller, List<Package>>? = null,
                          val defaultPaymentTypes: List<Type>? = null
    ) : Parcelable

    class MinimumOrderAmountNotReachedException(val minDeliveryAmount: Double) : BusinessException()
    class NoDeliveryOptionsException : BusinessException()
    class StorePaimentOnlineOnlyMaxReachedException(val maxOrderAllow: Double) : BusinessException()
    class MinModeOrderAmountException(minDeliveryAmount: Double) : BusinessException()
}

fun Deliveries.isNull(): Boolean {
    return itmDeliveryMethods == null && mkpDeliveryMethods == null
}
