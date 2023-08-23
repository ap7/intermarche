package com.intermarche.moninter.ui.checkout.payment

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod

object Data {
    val paymentOption = DeliveryMethod.PaymentOption(
        isExceptional = false,
        type = DeliveryMethod.PaymentOption.Type.TERMINAL,
        methods = listOf(
            DeliveryMethod.PaymentOption.Method.CARD,
            DeliveryMethod.PaymentOption.Method.CHECK,
        ),
    )
}
