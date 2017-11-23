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
            isLoyaltyActive = isLoyaltyActive,
            isDiscountActive = isDiscountActive,
            accessModes = mutableMapOf<AccessMode, DeliveryMethod>().apply {
                shipping?.let { put(SHIPPING, it.toDeliveryMethod()) }
                drive?.let { put(DRIVE, it.toDeliveryMethod()) }
                drive24?.let { put(DRIVE24, it.toDeliveryMethod()) }
                pickup?.let { put(PICKUP, it.toDeliveryMethod()) }
            }

    )
}

fun DeliveryMethodJson.toDeliveryMethod() = DeliveryMethod(
        serviceStatus = serviceStatus,
        volumeFees = volumeFees,
        locationFees = locationFees,
        minAmount = minAmount,
        firstDeliveryMsg = firstDeliveryMsg,
        smallCartThreshold = smallCartThreshold,
        bigCartThreshold = bigCartThreshold,
        smallCartNormalPricing = smallCartNormalPricing,
        normalCartNormalPricing = normalCartNormalPricing,
        bigCartNormalPricing = bigCartNormalPricing,
        smallCartIncreasedPricing = smallCartIncreasedPricing,
        normalCartIncreasedPricing = normalCartIncreasedPricing,
        bigCartIncreasedPricing = bigCartIncreasedPricing,
        smallCartPromoPricing = smallCartPromoPricing,
        normalCartPromoPricing = normalCartPromoPricing,
        bigCartPromoPricing = bigCartPromoPricing,
        hasLocationExtraCost = hasLocationExtraCost,
        locationExtraCostAmount = locationExtraCostAmount,
        floorType = floorType,
        hasVolumeExtraCost = hasVolumeExtraCost,
        volumeExtraCostAmount = volumeExtraCostAmount,
        daysList = daysList?.map { it.toDay() },
        paymentsList = paymentsList?.map { it.toPaymentMethod() },
        hasMobileParking = hasMobileParking
)


fun DeliveryMethodJson.DayJson.toDay() = DeliveryMethod.Day(
        date = date,
        timeSlots = timeSlots?.map { it.toTimeSlot() }
)


fun DeliveryMethodJson.PaymentMethodJson.toPaymentMethod() = DeliveryMethod.PaymentMethod(
        paymentMethod = paymentMethod,
        type = type,
        isBlockingOrderAmount = isBlockingOrderAmount,
        maxOrderAmount = maxOrderAmount,
        isBlockingFirstOrderAmount = isBlockingFirstOrderAmount,
        maxFirstOrderAmount = maxFirstOrderAmount,
        isBlockingAlcoholOrderAmount = isBlockingAlcoholOrderAmount,
        maxAlcoholOrderAmount = maxAlcoholOrderAmount,
        paymentCardList = paymentCardList)


fun DeliveryMethodJson.TimeSlotJson.toTimeSlot() = DeliveryMethod.TimeSlot(
        start = start,
        end = end,
        id = id,
        fees = fees,
        type = type,
        status = status,
        freeShipping = freeShipping)