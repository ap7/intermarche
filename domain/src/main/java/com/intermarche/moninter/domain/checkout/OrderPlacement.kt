package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod

data class OrderPlacement(val storeId: String,
                          val usedCreditNote: Boolean = false,
                          val deliveryInstruction: String?,
                          val acceptsSubstitution: Boolean = false,
                          val slotId: Int,
                          val smsInfos: SmsInfos?,
                          val usingLoyalty: Double = 0.0,
                          val discountId: Int = 0,
                          val nif: String? = null,
                          val deliveryMethod: Store.AccessMode,
                          val orderTypeId: String = "COMMANDE",
                          val paymentType: DeliveryMethod.PaymentOption.Type) {
    data class SmsInfos(val optin: Boolean, val phoneNumber: String?)
}

data class OrderRecap(val orderNumber: String)