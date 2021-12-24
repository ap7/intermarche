package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.checkout.OrderRequestJson.CustomerInfosJson
import com.intermarche.moninter.data.network.checkout.OrderRequestJson.DeliveryServiceProviderRequestJson
import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider

internal fun OrderPlacement.toJson(
    shoppingCart: LastSynchronizedShoppingCartJson,
    dateClient: String,
    isPaylineEnabled: Boolean = false,
    customerInfosJson: CustomerInfosJson? = null
) = OrderRequestJson(
    paymentTag = if (isPaylineEnabled) "PAYLINE" else null,
    shoppingCart = ShoppingCartJson(
        cartSnapshot = shoppingCart,
        events = listOf(),
        dateClient = dateClient
    ),
    storeId = storeId,
    deliveryInstruction = deliveryInstruction,
    slotId = slotId,
    smsInfos = smsInfos?.toJson(),
    deliveryMethodId = deliveryMethod,
    paymentOptionId = paymentType.toJson(),
    orderTypeId = orderTypeId,
    paymentCard = paymentCard?.toJson(),
    dicsountCode = discountCode,
    useCoupons = useCoupons,
    idJackpotAccepted = idJackpotAccepted,
    usingLoyalty = usingLoyalty,
    deliveryServiceProviderRequestJson = serviceProvider.toRequest(),
    customerInfosJson = customerInfosJson,
    needBag = needBag
)

internal fun OrderPlacement.SmsInfos.toJson(): OrderRequestJson.SmsInfosJson? =
    if (optin) OrderRequestJson.SmsInfosJson(optin = optin, phoneNumber = phoneNumber) else null

internal fun DeliveryMethod.PaymentOption.Type.toJson(): String = when (this) {
    Type.TERMINAL -> "BORNE"
    Type.ONLINE -> "EN_LIGNE"
    Type.PICKUP -> "RECEPTION"
    Type.DELIVERY -> "LIVRAISON"
}

fun ServiceProvider?.toRequest(): DeliveryServiceProviderRequestJson? {
    return this?.let {
        val privateData = it.privateData
        if (privateData != null) return DeliveryServiceProviderRequestJson(
            it.id,
            privateData
        ) else null
    }
}

internal fun OrderResponseJson.toOrderRecap(
    cartId: String?,
    cartItemsSnap: List<Item>
): OrderRecap {
    return OrderRecap(orderId = orderNumber!!, cartId = cartId, cartItemsSnap = cartItemsSnap)
}

internal fun OrderResponseJson.toOrderPaymentRedirection(
    cartId: String?,
    cartItemsSnap: List<Item>
) = OrderPaymentRedirection(url = url!!, cartItemsSnap = cartItemsSnap, cartId = cartId)

internal fun PaymentCard.toJson(): String = when (this) {
    DeliveryMethod.PaymentOption.PaymentCard.CB -> "CB"
    DeliveryMethod.PaymentOption.PaymentCard.VISA -> "VISA"
    DeliveryMethod.PaymentOption.PaymentCard.MASTERCARD -> "EUROCARD_MASTERCARD"
    DeliveryMethod.PaymentOption.PaymentCard.AMEX -> "AMEX"
}
