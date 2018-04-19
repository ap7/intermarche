package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard

data class OrderPlacement(val storeId: String,
                          val usedCreditNote: Boolean = false,
                          val deliveryInstruction: String?,
                          val acceptsSubstitution: Boolean = false,
                          val slotId: Int,
                          val smsInfos: SmsInfos?,
                          val usingLoyalty: Double = 0.0,
                          val discountId: Int = 0,
                          val nif: String? = null,
                          val deliveryMethod: String,
                          val orderTypeId: String = "COMMANDE",
                          val paymentType: DeliveryMethod.PaymentOption.Type,
                          var paymentCard: PaymentCard? = null) {
    data class SmsInfos(val optin: Boolean, val phoneNumber: String?)
}

data class OrderRecap(val orderNumber: String)

data class OrderPaymentRedirection(val url: String)