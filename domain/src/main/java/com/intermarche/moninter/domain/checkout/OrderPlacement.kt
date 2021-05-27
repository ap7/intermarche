package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.newcheckout.OrderContractOffline
import com.intermarche.moninter.domain.checkout.newcheckout.OrderContractOnline
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import kotlinx.android.parcel.Parcelize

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
                          val idJackpotAccepted: List<Int>? = null,
                          val paymentType: DeliveryMethod.PaymentOption.Type,
                          var paymentCard: PaymentCard? = null,
                          var serviceProvider: ServiceProvider? = null,
                          var needBag: Boolean? = null) {
    @Parcelize
    data class SmsInfos(val optin: Boolean, val phoneNumber: String?):Parcelable
}

data class OrderRecap(val orderId: String, val cartItemsSnap: List<Item>, val cartId: String?) : OrderContractOffline

data class OrderPaymentRedirection(val url: String, val cartItemsSnap: List<Item>, val cartId: String?) : OrderContractOnline

