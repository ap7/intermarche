package com.intermarche.moninter.ui.checkout.payment

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.VOLUME
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

class PaymentDetailsViewModel(cartPrice: Double,
                              val fees: List<Fee>,
                              val cashbackValue: Double,
                              val discountValue: Double,
                              val couponValue: Double) : AutobindedViewModel {
    override val layout: Int = R.layout.payment_balance_details
    override val variable: Int = BR.paymentDetails

    private val sortedFees = fees.associateBy { it.type }

    val cartTotal = cartPrice.toPriceLabel()

    val hasLoyaltyCashback = cashbackValue > 0
    val loyaltyCashback = (-cashbackValue).toPriceLabel(trim0s = true)

    //TODO: test
    val hasDiscount = discountValue > 0
    val discount = (-discountValue).toPriceLabel(trim0s = true)

    val hasCoupon = couponValue > 0
    val couponDiscount = (-couponValue).toPriceLabel(trim0s = true)

    val hasReduction = hasLoyaltyCashback || hasDiscount || hasCoupon

    val hasFees = fees.isNotEmpty()

    val hasPreparationFees = sortedFees[PREPARATION] != null
    fun getPreparationTextColor(context: Context, isEnabled: Boolean) = sortedFees[PREPARATION]?.amount?.toTextColor(context, isEnabled)
    fun getPreparationFeeAmount(context: Context) = sortedFees[PREPARATION]?.amount?.run {
        when {
            isFree -> {
                context.getString(R.string.free)
            }
            value == 0.0 -> {
                // Sepcial case for Preparation Fee in mkpV2, displaying "OFFERT"
                context.getString(R.string.given_fee)
            }
            else -> {
                PriceFormatter.format(Locale.getDefault(), currency, this.value)
            }
        }
    }

    fun getPreparationFeeAmountForRecap(context: Context) = sortedFees[PREPARATION]?.amount?.run {
            if (isFree) {
                context.getString(R.string.free)
            } else if (value == 0.0) {
                // Sepcial case for Preparation Fee in mkpV2, displaying "OFFERT"
                context.getString(R.string.given_fee)
            } else {
                PriceFormatter.format(Locale.getDefault(), currency, this.value)
            }
        }

    val hasDeliveryFees = sortedFees[DELIVERY] != null
    fun getDeliveryFeeAmount(context: Context) = sortedFees[DELIVERY]?.amount?.toLabel(context)

    val hasLiquidFees = sortedFees[VOLUME] != null
    fun getLiquidFeeAmount(context: Context) = sortedFees[VOLUME]?.amount?.toLabel(context)
    fun getLiquidFeeTextColor(context: Context, isEnabled: Boolean) = sortedFees[VOLUME]?.amount?.toTextColor(context, isEnabled)

    val hasFloorFees = sortedFees[LOCATION] != null
    fun getFloorFeeAmount(context: Context) = sortedFees[LOCATION]?.amount?.toLabel(context)
    fun getFloorFeeTextColor(context: Context, isEnabled: Boolean) = sortedFees[LOCATION]?.amount?.toTextColor(context, isEnabled)

    @VisibleForTesting
    val totalPrice = cartPrice + fees.filterNot { it.amount.isFree }.sumByDouble { it.amount.value } - (cashbackValue + discountValue + couponValue)

    val totalPriceWithoutLoyalty = totalPrice + cashbackValue
    val total = totalPrice.toPriceLabel()

    val isValid = totalPrice >= 1.0

    fun getItmShippingFees(): Double {
        return fees.filter {
            it.type == DELIVERY || it.type == PREPARATION
        }.sumByDouble { it.amount.value }
    }

    fun getItmPreparationFee(): Double {
        return fees.filter { fee -> fee.type == PREPARATION }.sumByDouble { it.amount.value }
    }

    fun getItmDeliveryFee(): Double {
        return fees.filter { fee -> fee.type == DELIVERY }.sumByDouble { it.amount.value }
    }

    fun getDeliveryExtraCost(): Double {
        return fees.filter { fee -> fee.type == DELIVERY || fee.type == VOLUME }.sumByDouble { it.amount.value }
    }
}

private fun Double.toPriceLabel(trim0s: Boolean = false): String = PriceFormatter.format(Locale.getDefault(), currency, this, round = trim0s)

private fun Amount.toLabel(context: Context): String =
        when {
            isFree -> context.getString(R.string.free)
            value == 0.0 -> context.getString(R.string.free_fee)
            else -> PriceFormatter.format(Locale.getDefault(), currency, this.value)
        }

private fun Amount.toTextColor(context: Context, isEnabled: Boolean = true): Int {
    return if (isEnabled) {
        when {
            isFree || value == 0.0 -> ContextCompat.getColor(context, R.color.package_price_free)
            else -> ContextCompat.getColor(context, R.color.black)
        }
    } else ContextCompat.getColor(context, R.color.grey_shade)
}