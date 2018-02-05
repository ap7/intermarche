package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.delivery.DeliveryMethodJson
import com.intermarche.moninter.data.network.delivery.OrderResponseJson
import com.intermarche.moninter.data.network.delivery.StoreDeliveryJson
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.checkout.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.defaultZone
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter


internal fun OrderPlacement.toJson(shoppingCart: LastSynchronizedShoppingCartJson) = OrderRequestJson(
        shoppingCart = ShoppingCartJson(shoppingCart, listOf()),
        storeId = storeId,
        deliveryInstruction = deliveryInstruction,
        slotId = slotId,
        smsInfos = smsInfos?.toJson(),
        deliveryMethodId = deliveryMethod.toJson(),
        paymentOptionId = paymentType.toJson(),
        orderTypeId = orderTypeId)

internal fun OrderPlacement.SmsInfos.toJson(): OrderRequestJson.SmsInfosJson? = if (optin) OrderRequestJson.SmsInfosJson(optin = optin, phoneNumber = phoneNumber) else null

internal fun AccessMode.toJson(): String = when (this) {
    Store.AccessMode.DRIVE -> "DRIVE"
    Store.AccessMode.DRIVE24 -> "DRIVE24"
    Store.AccessMode.PICKUP -> "DRIVEPIETON"
    Store.AccessMode.SHIPPING -> "DOMICILE"
}

internal fun DeliveryMethod.PaymentOption.Type.toJson(): String = when (this) {
    Type.TERMINAL -> "ALABORNE"
    Type.ONLINE -> "ENLIGNE"
    Type.PICKUP -> "ALARECEPTION"
    Type.DELIVERY -> "ALALIVRAISON"
}

internal fun OrderResponseJson.toOrderRecap() = OrderRecap(orderNumber = orderNumber)