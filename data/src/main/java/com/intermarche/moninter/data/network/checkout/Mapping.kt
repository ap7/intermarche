package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING


fun CheckoutResponse.toCheckoutMethods(): CheckoutMethods {
    return CheckoutMethods(
            isLoyaltyActive = isLoyaltyActive ?: false,
            isDiscountActive = isDiscountActive ?: false,
            deliveryMethods = mutableMapOf<AccessMode, DeliveryMethod>().apply {
                shipping?.let { put(SHIPPING, it.toDeliveryMethod()) }
                drive?.let { put(DRIVE, it.toDeliveryMethod()) }
                drive24?.let { put(DRIVE24, it.toDeliveryMethod()) }
                pickup?.let { put(PICKUP, it.toDeliveryMethod()) }
            }

    )
}

fun DeliveryMethodJson.toDeliveryMethod() = DeliveryMethod(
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


fun DeliveryMethodJson.DayJson.toDay() = DeliveryMethod.Day(
        date = date,
        timeSlots = timeSlots?.map { it.toTimeSlot() }
)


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


fun DeliveryMethodJson.TimeSlotJson.toTimeSlot() = DeliveryMethod.TimeSlot(
        start = start,
        end = end,
        id = id,
        fees = fees ?: 0,
        type = type,
        status = status,
        freeShipping = freeShipping ?: false)