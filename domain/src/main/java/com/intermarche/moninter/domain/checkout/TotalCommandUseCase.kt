package com.intermarche.moninter.domain.checkout

import androidx.annotation.Keep
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.Store
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.rx2.asFlow

@Keep
data class TotalCommand(
    val balance: Double = 0.0,

    val itemsCount: Int = 0,
    val total: Double = 0.0,
    val savings: Double? = null,

    val preparationCost: Double? = null,
    val shippingCost: Double? = null,
    val housingCost: Double? = null,

    val volumeCost: Double? = null,
    val vouchers: Double? = null,
    val discount: Double? = null,
    val cashback: Double? = null,

    val shippingCostItm: Double? = null,
)

class TotalCommandUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val userProfile: UserProfile,
) {
    private val deliveries get() = checkoutInfosRepository.checkoutData.deliveries
    val totalCommand = checkoutInfosRepository.checkoutDataObservable.asFlow()
        .map(::computeTotalCommand)

    val sellerCount: Int get() {
        var count = 0
        if (deliveries.itmDeliveryMethods != null) {
            count++
        }
        deliveries.mkpDeliveries?.size?.let { count = +it }
        return count
    }

    fun getCartPrice(sellerId: String = ITM_SELLER_ID): Double {
        return if (sellerId == ITM_SELLER_ID) {
            deliveries.itmDeliveryMethods?.cart?.amount ?: 0.0
        } else {
            deliveries.mkpDeliveries?.firstOrNull { it.cart.seller.id == sellerId }
                ?.cart?.amount ?: 0.0
        }
    }

    fun Double?.nullIfEqualsZero(): Double? = if (this == 0.0) null else this

    fun getProductCount(sellerId: String): Int {
        return if (sellerId == ITM_SELLER_ID) {
            deliveries.itmDeliveryMethods?.cart?.numberItems ?: 0
        } else {
            deliveries.mkpDeliveries?.firstOrNull { it.cart.seller.id == sellerId }
                ?.cart?.numberItems ?: 0
        }
    }

    @Suppress("NestedBlockDepth", "CyclomaticComplexMethod", "LongMethod")
    private fun computeTotalCommand(checkoutData: CheckoutData): TotalCommand {
        val savings = checkoutData.deliveries.valuations?.totalDiscount ?: 0.0
        val total = checkoutData.deliveries.amount + savings

        val cashback = -checkoutData.usedLoyalty
        val discount = -(
            checkoutData.usedDiscount?.computeImmediateAmount(getCartPrice(ITM_SELLER_ID))
                ?: 0.0
            )
        val vouchers = -checkoutData.getVouchersAmount()

        val shippingCostMKP = checkoutData.pickedPackages.values.flatten().sumOf {
            it.pickedShippingType?.price ?: 0.0
        }

        var shippingCostItm = 0.0
        var preparationCostItm: Double? = null
        var housingCost = 0.0
        var volumeCost = 0.0

        checkoutData.getChosenProvider()?.let {
            it.deliveryCost.apply {
                shippingCostItm = cost
                housingCost = locationFees
                volumeCost = volumeFees
            }
        } ?: run {
            checkoutData.getMethod()?.apply {
                if (accessMode == Store.AccessMode.SHIPPING) {
                    checkoutData.getSlot()?.let {
                        if (!it.freeShipping) {
                            shippingCostItm = it.fees
                            housingCost = locationFees
                            volumeCost = volumeFees
                        }
                    }
                } else {
                    preparationCostItm = checkoutData.getSlot()?.fees ?: 0.0
                }
            }
        }

        val balance = (
            total - savings +
                cashback + discount + vouchers + shippingCostMKP +
                shippingCostItm + housingCost + volumeCost +
                (preparationCostItm ?: 0.0)
            )

        return TotalCommand(
            balance = balance,
            itemsCount = checkoutData.deliveries.itemsCount,
            total = total,
            savings = -savings,

            preparationCost = preparationCostItm,
            shippingCost = computeShippingCostVisibility(
                shippingCostItm,
                shippingCostMKP,
                checkoutData,
            ),
            housingCost = housingCost.nullIfEqualsZero(),
            volumeCost = volumeCost.nullIfEqualsZero(),

            cashback = computeCashbackVisibility(cashback, checkoutData),
            discount = discount.nullIfEqualsZero(),
            vouchers = vouchers.nullIfEqualsZero(),

            shippingCostItm = shippingCostItm.takeIf {
                checkoutData.chosenAccessMode == Store.AccessMode.SHIPPING
            },
        )
    }

    private fun computeShippingCostVisibility(
        shippingCostItm: Double,
        shippingCostMKP: Double,
        checkoutData: CheckoutData,
    ): Double? {
        return (shippingCostItm + shippingCostMKP).let {
            if (it == 0.0 &&
                checkoutData.pickedPackages.isEmpty() &&
                checkoutData.chosenAccessMode != Store.AccessMode.SHIPPING
            ) {
                null
            } else {
                it
            }
        }
    }

    private fun computeCashbackVisibility(
        cashback: Double,
        checkoutData: CheckoutData,
    ): Double? {
        return if (cashback == 0.0 &&
            (
                checkoutData.deliveries.itmDeliveryMethods == null ||
                    userProfile.getAccount()?.isPro == true
                )
        ) {
            null
        } else {
            cashback
        }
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
