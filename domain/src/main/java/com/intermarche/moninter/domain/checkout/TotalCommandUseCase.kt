package com.intermarche.moninter.domain.checkout

import androidx.annotation.Keep
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.getFees
import io.reactivex.Observable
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
    val cashback: Double? = null
)

class TotalCommandUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val shoppingCart: ShoppingCart,
    private val userProfile: UserProfile
) {
    val totalCommand = checkoutInfosRepository.checkoutDataObservable.asFlow()
        .map(::computeTotalCommand)

    val totalPayable: Observable<Double> =
        checkoutInfosRepository.checkoutDataObservable.map(::computeTotalPayable)
            .distinctUntilChanged()

    val totalPayableValue get() = computeTotalPayable(checkoutInfosRepository.checkoutData)

    val savings: Double
        get() = shoppingCart.lastValorisationForCarts.value?.values?.sumOf {
            it.totalDiscount ?: 0.0
        } ?: 0.0

    val count get() = shoppingCart.getTotalItemsCount()

    val sellerCount get() = shoppingCart.getSellerCount()

    fun getCartPrice(sellerId: String = ITM_SELLER_ID): Double {
        return shoppingCart.getCartPrice(sellerId)
    }

    fun Double?.nullIfEqualsZero(): Double? = if (this == 0.0) null else this

    fun getProductCount(sellerId: String): Int {
        return shoppingCart.getItems(sellerId = sellerId).size
    }

    @Suppress("NestedBlockDepth")
    private fun computeTotalCommand(checkoutData: CheckoutData): TotalCommand {
        val total = shoppingCart.getTotalCartsPrice() + savings

        val cashback = - checkoutData.usedLoyalty
        val discount = - (checkoutData.usedDiscount?.computeImmediateAmount(shoppingCart.totalPriceItm) ?: 0.0)
        val vouchers = - checkoutData.getVouchersAmount()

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
                    shippingCostItm = checkoutData.getSlot()?.let {
                        if (it.freeShipping) 0.0 else it.fees
                    } ?: 0.0
                    housingCost = locationFees
                    volumeCost = volumeFees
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
            itemsCount = count,
            total = total,
            savings = - savings,

            preparationCost = preparationCostItm,
            shippingCost = computeShippingCostVisibility(
                shippingCostItm, shippingCostMKP, checkoutData
            ),
            housingCost = housingCost.nullIfEqualsZero(),
            volumeCost = volumeCost.nullIfEqualsZero(),

            cashback = computeCashbackVisibility(cashback, checkoutData),
            discount = discount.nullIfEqualsZero(),
            vouchers = vouchers.nullIfEqualsZero()
        )
    }

    private fun computeShippingCostVisibility(
        shippingCostItm: Double,
        shippingCostMKP: Double,
        checkoutData: CheckoutData
    ): Double? {
        return (shippingCostItm + shippingCostMKP).let {
            if (it == 0.0 &&
                checkoutData.pickedPackages.isEmpty() &&
                checkoutData.chosenAccessMode != Store.AccessMode.SHIPPING
            ) {
                null
            } else it
        }
    }

    private fun computeCashbackVisibility(
        cashback: Double,
        checkoutData: CheckoutData
    ): Double? {
        return if (cashback == 0.0 &&
            (
                checkoutData.deliveries.itmDeliveryMethods == null ||
                    userProfile.getAccount()?.isPro == true
                )
        ) null else cashback
    }

    @Deprecated("")
    private fun computeTotalPayable(data: CheckoutData): Double {
        var total = shoppingCart.getTotalCartsPrice()

        // MKP packages
        total += data.pickedPackages.values.flatten().sumOf { it.pickedShippingType?.price ?: 0.0 }

        total += getFees(data)
        // fees.sumByDouble { if (it.amount.isFree) .0 else it.amount.value }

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
            return method.getFees(
                selectedSlot,
                selectedSlot.serviceProviders.find { it.id == data.chosenDeliveryProviderId }
            )
                .sumOf { if (it.amount.isFree) .0 else it.amount.value }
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
