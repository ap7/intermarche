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


internal fun StoreDeliveryJson.toCheckoutMethods(): CheckoutMethods {
    return CheckoutMethods(
            isLoyaltyActive = isLoyaltyActive ?: false,
            isDiscountActive = isDiscountActive ?: false,
            deliveryMethods = mutableMapOf<AccessMode, DeliveryMethod>().apply {
                shipping?.let { put(AccessMode.SHIPPING, it.toDeliveryMethod(AccessMode.SHIPPING)) }
                drive?.let { put(AccessMode.DRIVE, it.toDeliveryMethod(AccessMode.DRIVE)) }
                drive24?.let { put(AccessMode.DRIVE24, it.toDeliveryMethod(AccessMode.DRIVE24)) }
                pickup?.let { put(AccessMode.PICKUP, it.toDeliveryMethod(AccessMode.PICKUP)) }
            }.toMap()

    )
}

internal fun DeliveryMethodJson.toDeliveryMethod(accessMode: AccessMode) = DeliveryMethod(
        accessMode = accessMode,
        serviceStatus = serviceStatus,
        volumeFees = volumeFees ?: 0.0,
        locationFees = locationFees ?: 0.0,
        minAmount = minAmount,
        firstDeliveryMsg = firstDeliveryMsg,
        smallCartThreshold = smallCartThreshold ?: 0,
        bigCartThreshold = bigCartThreshold ?: 0,
        smallCartNormalPricing = smallCartNormalPricing ?: 0.0,
        normalCartNormalPricing = normalCartNormalPricing ?: 0.0,
        bigCartNormalPricing = bigCartNormalPricing ?: 0.0,
        smallCartIncreasedPricing = smallCartIncreasedPricing ?: 0.0,
        normalCartIncreasedPricing = normalCartIncreasedPricing ?: 0.0,
        bigCartIncreasedPricing = bigCartIncreasedPricing ?: 0.0,
        smallCartPromoPricing = smallCartPromoPricing ?: 0.0,
        normalCartPromoPricing = normalCartPromoPricing ?: 0.0,
        bigCartPromoPricing = bigCartPromoPricing ?: 0.0,
        hasLocationExtraCost = hasLocationExtraCost ?: false,
        locationExtraCostAmount = locationExtraCostAmount ?: 0.0,
        floorType = floorType,
        hasVolumeExtraCost = hasVolumeExtraCost ?: false,
        volumeExtraCostAmount = volumeExtraCostAmount ?: 0.0,
        daysList = daysList?.map { it.toDay() } ?: listOf(),
        paymentsList = paymentsList?.map { it.toPaymentOption() } ?: listOf(),
        hasMobileParking = hasMobileParking ?: false
)


internal fun DeliveryMethodJson.DayJson.toDay(): DeliveryMethod.Day {
    val date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
    return DeliveryMethod.Day(
            date = date,
            timeSlots = timeSlots?.map { it.toTimeSlot(date) } ?: listOf()
    )
}


internal fun DeliveryMethodJson.PaymentOptionJson.toPaymentOption() = DeliveryMethod.PaymentOption(
        method = paymentMethod.toPaymentMethod(),
        type = type.toPaymentType(),
        isBlockingOrderAmount = isBlockingOrderAmount ?: false,
        maxOrderAmount = maxOrderAmount ?: 0.0,
        isBlockingFirstOrderAmount = isBlockingFirstOrderAmount ?: false,
        maxFirstOrderAmount = maxFirstOrderAmount ?: 0.0,
        isBlockingAlcoholOrderAmount = isBlockingAlcoholOrderAmount ?: false,
        maxAlcoholOrderAmount = maxAlcoholOrderAmount ?: 0.0,
        paymentCardList = paymentCardList ?: listOf())

private var timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

internal fun DeliveryMethodJson.TimeSlotJson.toTimeSlot(date: LocalDate): DeliveryMethod.TimeSlot {
    var startSlot = start
    var endSlot = end
    var slotStatus = status.toSlotStatus()
    if (start == null || end == null) {
        startSlot = "00:00"
        endSlot = "00:00"
        slotStatus = DeliveryMethod.TimeSlot.Status.UNAVAILABLE
    }
    return DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date, LocalTime.parse(startSlot, timeFormatter), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date, LocalTime.parse(endSlot, timeFormatter), ZONE_ID_PARIS),
            id = id,
            fees = fees ?: 0.0,
            type = type.toSlotType(),
            status = slotStatus,
            freeShipping = freeShipping ?: false)

}

internal fun String?.toSlotStatus(): DeliveryMethod.TimeSlot.Status = when (this) {
    "Disponible" -> DeliveryMethod.TimeSlot.Status.AVAILABLE
    "Indisponible" -> DeliveryMethod.TimeSlot.Status.UNAVAILABLE
    "Complet" -> DeliveryMethod.TimeSlot.Status.FULL
    "Ferie" -> DeliveryMethod.TimeSlot.Status.HOLIDAY
    else -> DeliveryMethod.TimeSlot.Status.UNAVAILABLE
}

internal fun String?.toSlotType(): DeliveryMethod.TimeSlot.PeriodType = when (this) {
    "PeriodeNormale" -> DeliveryMethod.TimeSlot.PeriodType.NORMAL
    "PeriodeMajoree" -> DeliveryMethod.TimeSlot.PeriodType.INCREASED
    "PeriodePromo" -> DeliveryMethod.TimeSlot.PeriodType.PROMO
    else -> DeliveryMethod.TimeSlot.PeriodType.NORMAL
}

internal fun String?.toPaymentType(): DeliveryMethod.PaymentOption.Type = when (this) {
    "ALaBorne" -> DeliveryMethod.PaymentOption.Type.TERMINAL
    "EnLigne" -> DeliveryMethod.PaymentOption.Type.ONLINE
    "ALaReception" -> DeliveryMethod.PaymentOption.Type.PICKUP
    "ALaLivraison" -> DeliveryMethod.PaymentOption.Type.DELIVERY
    else -> DeliveryMethod.PaymentOption.Type.ONLINE
}

internal fun String?.toPaymentMethod(): DeliveryMethod.PaymentOption.Method = when (this) {
    "CB" -> DeliveryMethod.PaymentOption.Method.CARD
    "Cheque" -> DeliveryMethod.PaymentOption.Method.CHECK
    else -> DeliveryMethod.PaymentOption.Method.CARD
}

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