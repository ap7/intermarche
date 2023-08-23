package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.account.management.asUserAddress
import com.intermarche.moninter.data.network.account.management.toBillingAddress
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson
import com.intermarche.moninter.data.network.cart.shippingTypeToEnum
import com.intermarche.moninter.data.network.cart.toDomain
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderJson
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.CANCELED
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.CONTACT_STORE
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.DELIVERED
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.DELIVERY_IN_PROGRESS
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.INITIALIZED
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.PENDING
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.PREPARATION_IN_PROGRESS
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.PREPARED
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.REFUSED
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.SENT_BO
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.SENT_BO_FAILED
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.SENT_BO_TIMEOUT
import com.intermarche.moninter.data.network.checkout.OfflineOrderResponseJson.OrderStatusJson.VALIDATED
import com.intermarche.moninter.data.network.store.delivery.toPaymentType
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.ShippingType
import com.intermarche.moninter.domain.checkout.OrderResponse
import com.intermarche.moninter.domain.checkout.OrderResponse.Order
import com.intermarche.moninter.domain.checkout.OrderResponse.OrderStatus
import com.intermarche.moninter.domain.checkout.SmsInfos
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod

fun OfflineOrderResponseJson.toOrderResponse(countries: List<Country>): OrderResponse {
    return OrderResponse(
        amount = amount,
        billingAddress = billingAddress?.toBillingAddress(countries.associateBy { it.code }),
        id = id,
        orders = orders?.map { it.toOrder() },
        shippingAddress = shippingAddress?.asUserAddress(countries.associateBy { it.code }),
        smsInfos = smsInfos?.toSmsInfo(),
        valuations = valuations?.toDomain(),
        paymentType = paymentType.toPaymentType(),
    )
}

fun OrderValidationJson.toOrderResponse(countries: List<Country>): OrderResponse {
    return OrderResponse(
        amount = amount,
        billingAddress = billingAddress?.toBillingAddress(countries.associateBy { it.code }),
        id = id,
        orders = orders?.map { it.toOrder() },
        shippingAddress = shippingAddress?.asUserAddress(countries.associateBy { it.code }),
        smsInfos = smsInfos?.toSmsInfo(),
        valuations = valuations?.toDomain(),
        paymentType = DeliveryMethod.PaymentOption.Type.ONLINE,
    )
}

private fun SmsInfosJson.toSmsInfo(): SmsInfos {
    return SmsInfos(optin, phoneNumber)
}

fun OrderJson.toOrder(): Order {
    val totalDeliveryCost = (
        (deliveryCost ?: selectedShippingPrice ?: 0.0) +
            (volumeExtraCost ?: 0.0) +
            (housingExtraCost ?: 0.0)
        )

    val consolidatedPaidAmount = (paidAmount ?: 0.0) - (usedLoyaltyAmount ?: 0.0)

    val consolidatedAmount = (
        (amount ?: 0.0) -
            totalDeliveryCost +
            (valuations?.totalDiscount?.takeIf { totalBriAmount == null } ?: 0.0)
        )

    return Order(
        id = id,
        backOfficeOrderId = backOfficeOrderId,
        status = status?.toOrderStatus(),
        catalog = catalog,
        seller = seller.toSeller(),
        amount = consolidatedAmount,
        paidAmount = consolidatedPaidAmount,
        totalBriAmount = totalBriAmount ?: valuations?.totalDiscount,
        usedLoyaltyAmount = usedLoyaltyAmount,
        voucherAmount = voucherAmount,
        discountCodeAmount = discountCodeAmount,
        itemsCount = itemsNumber ?: 0,
        deliveryType = deliveryType?.toAccessMode(),
        deliveryCost = deliveryCost ?: selectedShippingPrice,
        volumeExtraCost = volumeExtraCost,
        housingExtraCost = housingExtraCost,
        mkpShippingType = selectedShippingType?.let {
            ShippingType(
                type = shippingTypeToEnum(selectedShippingType),
                name = selectedShippingName,
                price = selectedShippingPrice,
                totalDeliveryTime = leadTimeToShip,
            )
        },
    )
}

private fun OrderStatusJson.toOrderStatus(): OrderResponse.OrderStatus? {
    return when (this) {
        INITIALIZED -> OrderStatus.INITIALIZED
        SENT_BO -> OrderStatus.SENT_BO
        SENT_BO_FAILED -> OrderStatus.SENT_BO_FAILED
        SENT_BO_TIMEOUT -> OrderStatus.SENT_BO_TIMEOUT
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
