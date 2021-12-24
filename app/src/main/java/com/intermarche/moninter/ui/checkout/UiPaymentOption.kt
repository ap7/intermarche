package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.system.AndroidResources

data class UiPaymentOption(
    val label: String,
    val value: PaymentOption,
    val maxOrderAllowed: Double? = null
) {
    override fun toString() = label
}

fun PaymentOption.toUiPaymentOption(androidResources: AndroidResources): UiPaymentOption =
    when (type) {
        PaymentOption.Type.TERMINAL -> UiPaymentOption(
            androidResources.getString(R.string.payment_type_terminal),
            this
        )
        PaymentOption.Type.ONLINE -> UiPaymentOption(
            androidResources.getString(R.string.payment_type_online),
            this,
            if (isBlockingOrderAmount) this.maxOrderAmount else null
        )
        PaymentOption.Type.PICKUP -> UiPaymentOption(
            androidResources.getString(R.string.payment_type_pickup),
            this
        )
        PaymentOption.Type.DELIVERY -> UiPaymentOption(
            androidResources.getString(R.string.payment_type_delivery),
            this
        )
    }
