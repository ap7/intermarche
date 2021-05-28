package com.intermarche.moninter.data.network.checkout.newcheckout

import com.intermarche.moninter.data.network.account.management.asUserAddress
import com.intermarche.moninter.data.network.account.management.toBillingAddress
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.shippingTypeToEnum
import com.intermarche.moninter.data.network.cart.newcart.toDomain
import com.intermarche.moninter.data.network.checkout.OrderRequestJson.SmsInfosJson
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderJson
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.CANCELED
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.CONTACT_STORE
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.DELIVERED
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.DELIVERY_IN_PROGRESS
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.INITIALIZED
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.PENDING
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.PREPARATION_IN_PROGRESS
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.PREPARED
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.REFUSED
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.SENT_BO
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.SENT_BO_FAILED
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.SENT_BO_TIMEOUT
import com.intermarche.moninter.data.network.checkout.newcheckout.OrderResponseJson.OrderStatusJson.VALIDATED
import com.intermarche.moninter.data.network.order.toAccessMode
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.ShippingType
import com.intermarche.moninter.domain.checkout.OrderPlacement.SmsInfos
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.Order
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.OrderStatus
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig


fun OrderResponseJson.toOrderResponse(countries: List<Country>): OrderResponse {
    return OrderResponse(amount,
                         billingAddress?.toBillingAddress(countries.associateBy { it.code }),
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
                     billingAddress?.toBillingAddress(countries.associateBy { it.code }),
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
                 deliveryType?.let {
                     it.toAccessMode()
                 },
                 discountCodeAmount,
                 id,
                 itemsNumber,
                 Package(leadTimeToShip = leadTimeToShip,
                         totalDeliveryTime = if (FeatureFlippingConfig.isDeliveryTimeEnabled()) totalDeliveryTime else null,
                         allowedShippingTypes = emptyList(), items = emptyList(), pickedShippingType = ShippingType(shippingTypeToEnum(selectedShippingType ?: ""), selectedShippingName, selectedShippingPrice)),
                 seller.toSeller(),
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
        SENT_BO_TIMEOUT ->OrderStatus.SENT_BO_TIMEOUT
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

private fun CartSellerJson.toSeller(): CartSeller {
    return CartSeller(id, name)
}
