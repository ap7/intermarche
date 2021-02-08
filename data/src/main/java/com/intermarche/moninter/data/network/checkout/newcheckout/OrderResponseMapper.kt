package com.intermarche.moninter.data.network.checkout.newcheckout

import com.intermarche.moninter.data.network.account.management.asUserAddress
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.toDomain
import com.intermarche.moninter.data.network.checkout.OrderRequestJson.SmsInfosJson
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderJson
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.*
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.checkout.OrderPlacement.SmsInfos
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.Order
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.OrderStatus
import com.intermarche.moninter.domain.order.OrderPlaced


fun OrderResponseJson.toOrderResponse(countries: List<Country>): OrderResponse {
    return OrderResponse(amount,
                         billingAddress?.asUserAddress(countries.associateBy { it.code }),
                         id,
                         orders?.map { it.toOrder() },
                         shippingAddress?.asUserAddress(countries.associateBy { it.code }),
                         smsInfos?.toSmsInfo(),
                         valuations?.toDomain(),
                         url,
                         paymentType)
}

fun OrderValidationJson.toOrderRecap(countries: List<Country>): OrderData {
    return OrderData(amount,
            billingAddress?.asUserAddress(countries.associateBy { it.code }),
            id,
            orders?.map { it.toOrder() },
            shippingAddress?.asUserAddress(countries.associateBy { it.code }),
            smsInfos?.toSmsInfo(),
            valuations?.toDomain(),
            OrderPlaced.PaymentOption.Type.ONLINE.name)
}

private fun SmsInfosJson.toSmsInfo(): SmsInfos {
    return SmsInfos(optin, phoneNumber)
}


fun OrderJson.toOrder(): Order {
    return Order(amount,
                 backOfficeOrderId,
                 catalog,
                 deliveryType,
                 discountCodeAmount,
                 id,
                 itemsNumber,
                 leadTimeToShip,
                 selectedShippingType,
                 seller?.toSeller(),
                 shippingPrice,
                 status?.toOrderStatus(),
                 usedLoyaltyAmount,
                 valuations?.toDomain(),
                 voucherAmount)
}

private fun OrderStatusJson.toOrderStatus(): OrderResponse.OrderStatus? {
    return when (this) {
        INITIALIZED -> OrderStatus.INITIALIZED
        SENT_BO -> OrderStatus.SENT_BO
        SENT_BO_FAILED -> OrderStatus.SENT_BO_FAILED
        PENDING -> OrderStatus.PENDING
        VALIDATED -> OrderStatus.VALIDATED
        PREPARATION_IN_PROGRESS -> OrderStatus.PREPARATION_IN_PROGRESS
        PREPARED -> OrderStatus.PREPARED
        DELIVERY_IN_PROGRESS -> OrderStatus.DELIVERY_IN_PROGRESS
        DELIVERED -> OrderStatus.DELIVERED
        REFUSED -> OrderStatus.REFUSED
        CANCELED -> OrderStatus.CANCELED
        CONTACT_STORE -> OrderStatus.CONTACT_STORE
    }
}

private fun CartSellerJson.toSeller(): CartSeller? {
    return CartSeller(id, name)
}
