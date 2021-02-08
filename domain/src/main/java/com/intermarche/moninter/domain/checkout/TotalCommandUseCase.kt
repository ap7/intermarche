package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.delivery.getFees
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Observable

class TotalCommandUseCase(
        private val checkoutInfosRepository: CheckoutInfosRepository,
        private val shoppingCart: ShoppingCart) {

    val totalPayable: Observable<Double> = checkoutInfosRepository.checkoutDataObservable.map(::computeTotalPayable).distinctUntilChanged()

    val totalPayableValue get() = computeTotalPayable(checkoutInfosRepository.checkoutData)

    val savings: Double
        get() = if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            shoppingCart.lastValorisationForCartsV2.value?.values?.sumByDouble {
                it.totalDiscount ?: 0.0
            } ?: 0.0
        } else {
            // Unused if MKP V2 disabed
            0.0
        }

    val count get() = shoppingCart.getTotalItemsCount()

    val sellerCount get() = shoppingCart.getSellerCount()


    fun getCartPrice(sellerId: String = ITM_SELLER_ID): Double {
        return if (!FeatureFlippingConfig.isMarketplacev2Enabled()) {
            shoppingCart.totalPriceItm
        } else {
            shoppingCart.getCartPrice(sellerId)
        }
    }

    fun getProductCount(sellerId: String): Int {
        return if (!FeatureFlippingConfig.isMarketplacev2Enabled()) {
            shoppingCart.countUniqueItm
        } else {
            shoppingCart.getItems(sellerId = sellerId).size
        }
    }

    fun getOrderItemsCount(): Int {
        return if (!FeatureFlippingConfig.isMarketplacev2Enabled()) {
            shoppingCart.countUniqueItm
        } else {
            shoppingCart.getTotalItemsCount()
        }
    }

    private fun computeTotalPayable(data: CheckoutData): Double {
        var total = if (FeatureFlippingConfig.isMarketplacev2Enabled())
            shoppingCart.getTotalCartsPrice()
        else shoppingCart.totalPriceItm

        // MKP packages
        total += data.pickedPackages.values.flatten().sumByDouble {
            it.pickedShippingType?.price ?: 0.0
        }

        total += getFees(data)
        //fees.sumByDouble { if (it.amount.isFree) .0 else it.amount.value }

        // itm reductions :
        total -= data.usedLoyalty
        total -= data.usedDiscount?.computeImmediateAmount(shoppingCart.totalPriceItm) ?: 0.0
        if (data.useVouchers == true) {
            total -= data.usableVouchersAmount
        }
        return total
    }

    private fun getFees(data: CheckoutData): Double {
        val method = data.getMethod()
        val selectedSlot = data.getSlot()
        if (method != null && selectedSlot != null) {
            return method.getFees(selectedSlot,
                                  selectedSlot.serviceProviders.find { it.id == data.chosenDeliveryProviderId })
                    .sumByDouble { if (it.amount.isFree) .0 else it.amount.value }
        } else return 0.0
    }
}


fun PaymentBenefit.computeImmediateAmount(itmCartPrice: Double): Double {
    return if (this is BenefitCode.DiscountBenefit && isImmediate) {
        when (type) {
            Type.AMOUNT -> discountAmount
            Type.PERCENTAGE -> Math.round(discountAmount * itmCartPrice).toDouble() / 100
        }
    } else {
        0.0
    }
}
