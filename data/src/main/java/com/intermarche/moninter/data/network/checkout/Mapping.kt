package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter


fun CheckoutResponse.toCheckoutMethods(): CheckoutMethods {
    return CheckoutMethods(
            isLoyaltyActive = isLoyaltyActive ?: false,
            isDiscountActive = isDiscountActive ?: false,
            deliveryMethods = mutableMapOf<AccessMode, DeliveryMethod>().apply {
                shipping?.let { put(SHIPPING, it.toDeliveryMethod(SHIPPING)) }
                drive?.let { put(DRIVE, it.toDeliveryMethod(DRIVE)) }
                drive24?.let { put(DRIVE24, it.toDeliveryMethod(DRIVE24)) }
                pickup?.let { put(PICKUP, it.toDeliveryMethod(PICKUP)) }
            }

    )
}

fun DeliveryMethodJson.toDeliveryMethod(accessMode: AccessMode) = DeliveryMethod(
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
        paymentsList = paymentsList?.map { it.toPaymentMethod() } ?: listOf(),
        hasMobileParking = hasMobileParking ?: false
)


fun DeliveryMethodJson.DayJson.toDay(): DeliveryMethod.Day {
    val date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
    return DeliveryMethod.Day(
            date = date,
            timeSlots = timeSlots?.map { it.toTimeSlot(date) } ?: listOf()
    )
}


fun DeliveryMethodJson.PaymentMethodJson.toPaymentMethod() = DeliveryMethod.PaymentMethod(
        paymentMethod = paymentMethod,
        type = type,
        isBlockingOrderAmount = isBlockingOrderAmount ?: false,
        maxOrderAmount = maxOrderAmount ?: 0.0,
        isBlockingFirstOrderAmount = isBlockingFirstOrderAmount ?: false,
        maxFirstOrderAmount = maxFirstOrderAmount ?: 0.0,
        isBlockingAlcoholOrderAmount = isBlockingAlcoholOrderAmount ?: false,
        maxAlcoholOrderAmount = maxAlcoholOrderAmount ?: 0.0,
        paymentCardList = paymentCardList ?: listOf())


fun DeliveryMethodJson.TimeSlotJson.toTimeSlot(date: LocalDate): DeliveryMethod.TimeSlot {
    var startSlot = start
    var endSlot = end
    var slotStatus = status.toSlotStatus()
    if (start == null || end == null) {
        startSlot = "00:00"
        endSlot = "00:00"
        slotStatus = DeliveryMethod.TimeSlotStatus.UNAVAILABLE
    }
    return DeliveryMethod.TimeSlot(
            date = date,
            start = startSlot!!,
            end = endSlot!!,
            id = id,
            fees = fees ?: 0.0,
            type = type.toSlotType(),
            status = slotStatus,
            freeShipping = freeShipping ?: false)

}

internal fun String?.toSlotStatus(): DeliveryMethod.TimeSlotStatus = when (this) {
    "Disponible" -> DeliveryMethod.TimeSlotStatus.AVAILABLE
    "Indisponible" -> DeliveryMethod.TimeSlotStatus.UNAVAILABLE
    "Complet" -> DeliveryMethod.TimeSlotStatus.FULL
    "Ferie" -> DeliveryMethod.TimeSlotStatus.HOLIDAY
    else -> DeliveryMethod.TimeSlotStatus.UNAVAILABLE
}

internal fun String?.toSlotType(): DeliveryMethod.TimeSlotPeriodType = when (this) {
    "PeriodeNormale" -> DeliveryMethod.TimeSlotPeriodType.NORMAL
    "PeriodeMajoree" -> DeliveryMethod.TimeSlotPeriodType.INCREASED
    "PeriodePromo" -> DeliveryMethod.TimeSlotPeriodType.PROMO
    else -> DeliveryMethod.TimeSlotPeriodType.NORMAL
}