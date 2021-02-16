package com.intermarche.moninter.ui.checkout.payment

import android.content.Context
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.*
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.utils.PriceFormatter

class PaymentDeliveryFeesViewModel: AutobindedViewModel {
    override val layout: Int = R.layout.payment_delivery_fees
    override val variable: Int = BR.viewModel

    val lines: List<AutobindedViewModel>

    constructor(pkgs: List<SynchronizedItems.Delivery.Package>) {
        lines = listOf(PaymentDeliveryFeesLineViewModel(
                null,
                pkgs.sumByDouble { it.pickedShippingType?.price?: 0.0 }))
    }

    constructor(fees: List<Fee>, isItm: Boolean) {
        val lines = ArrayList<AutobindedViewModel>()

        listOf(PREPARATION, DELIVERY, VOLUME, LOCATION).forEach {type ->
            val fee = fees.find { it.type == type }
            if (fee != null) {
                when (type) {
                    PREPARATION,
                    DELIVERY -> lines.add(PaymentDeliveryFeesLineViewModel(type, fee.amount.value))
                    VOLUME,
                    LOCATION -> if (fee.amount.value > 0)
                        lines.add(PaymentDeliveryFeesLineViewModel(type, fee.amount.value))
                }
            }
        }

        this.lines = lines
    }
}

class PaymentDeliveryFeesLineViewModel(type: Fee.Type?, price: Double?): AutobindedViewModel {
    override val layout: Int = R.layout.payment_delivery_fees_line
    override val variable: Int = BR.model

    val label = when (type) {
        PREPARATION -> R.string.payment_fees_preparation
        DELIVERY -> R.string.payment_fees_shipping
        VOLUME -> R.string.payment_fees_liquid
        LOCATION -> R.string.payment_fees_floor
        else -> R.string.payment_fees_shipping_mkp
    }

    val isFree = (price?: 0.0) == 0.0
    val freeRes = if (type == PREPARATION) R.string.given_fee else R.string.free_fee

    val priceFormatted = PriceFormatter.format(price = price?: 0.0)
}
