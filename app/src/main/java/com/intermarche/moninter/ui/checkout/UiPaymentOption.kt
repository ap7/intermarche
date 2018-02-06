package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.system.StringResource

data class UiPaymentOption(val label: String, val value: PaymentOption) {
    override fun toString() = label
}

fun PaymentOption.toUiPaymentOption(stringResource: StringResource): UiPaymentOption = when (type) {
    PaymentOption.Type.TERMINAL -> UiPaymentOption(stringResource.getValue(R.string.payment_type_terminal), this)
    PaymentOption.Type.ONLINE -> UiPaymentOption(stringResource.getValue(R.string.payment_type_online), this)
    PaymentOption.Type.PICKUP -> UiPaymentOption(stringResource.getValue(R.string.payment_type_pickup), this)
    PaymentOption.Type.DELIVERY -> UiPaymentOption(stringResource.getValue(R.string.payment_type_delivery), this)
}