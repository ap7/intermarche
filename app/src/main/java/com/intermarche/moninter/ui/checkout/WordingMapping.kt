package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod

fun DeliveryMethod.PaymentOption.Method.toLabel() = MonInterApplication.getStringI18N(
    when (this) {
        DeliveryMethod.PaymentOption.Method.CHECK -> R.string.payment_method_check
        DeliveryMethod.PaymentOption.Method.CARD -> R.string.payment_method_card
        DeliveryMethod.PaymentOption.Method.PAYPAL -> R.string.payment_method_paypal
    },
)
