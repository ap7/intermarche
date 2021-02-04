package com.intermarche.moninter.domain.checkout.newcheckout

import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.SynchronizedItems.Valorization
import com.intermarche.moninter.domain.checkout.OrderPlacement.SmsInfos
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.Order

data class OrderData(
        val amount: Double?,
        val billingAddress: UserAddress?,
        val id: String?,
        val orders: List<Order>?,
        val shippingAddress: UserAddress?,
        val smsInfos: SmsInfos?,
        val valuations: Valorization?,
        val paymentType: String
)  : OrderContractOffline