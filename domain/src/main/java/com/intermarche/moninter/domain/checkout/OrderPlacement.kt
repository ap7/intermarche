package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard

data class OrderPlacement(val storeId: String,
                          val useCoupons: Boolean = false,
                          @Deprecated("Instructions are now part of the address") val deliveryInstruction: String? = null,
                          val acceptsSubstitution: Boolean = false,
                          val slotId: Int,
                          val smsInfos: SmsInfos?,
                          val usingLoyalty: Double,
                          val discountCode: String?,
                          val nif: String? = null,
                          val deliveryMethod: String,
                          val orderTypeId: String = "COMMANDE",
                          val paymentType: DeliveryMethod.PaymentOption.Type,
                          var paymentCard: PaymentCard? = null) {
    data class SmsInfos(val optin: Boolean, val phoneNumber: String?)
}

data class OrderRecapWithCartItemSnap(val orderId: String, val cartItemsSnap: List<Item>)

data class OrderRecap(val orderNumber: String)

data class OrderPaymentRedirection(val url: String, val cartItemsSnap: List<Item>)