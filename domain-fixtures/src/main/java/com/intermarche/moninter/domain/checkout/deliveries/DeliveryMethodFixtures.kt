package com.intermarche.moninter.domain.checkout.deliveries

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

private val ZONE_ID_PARIS: ZoneId = ZoneId.of("Europe/Paris")
private val date3 = LocalDate.parse("2017-11-23", DateTimeFormatter.ISO_LOCAL_DATE)

val timeSlotFixture = DeliveryMethod.TimeSlot(
    start = ZonedDateTime.of(date3, LocalTime.of(8, 30), ZONE_ID_PARIS),
    end = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
    id = 40056,
    fees = 3.0,
    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
    freeShipping = true,
    rayonTimeSlots = emptyList(),
    minFees = null
)

val deliveryMethodFixture = DeliveryMethod(
    accessMode = Store.AccessMode.SHIPPING,
    deliveryType = DeliveryType.DOMICILE,
    serviceStatus = null,
    volumeFees = 0.0,
    locationFees = 0.0,
    minAmount = 40.0,
    maxVolume = null,
    firstDeliveryMsg = null,
    smallCartThreshold = 0,
    bigCartThreshold = 0,
    smallCartNormalPricing = 0.0,
    normalCartNormalPricing = 0.0,
    bigCartNormalPricing = 0.0,
    smallCartIncreasedPricing = 0.0,
    normalCartIncreasedPricing = 0.0,
    bigCartIncreasedPricing = 0.0,
    smallCartPromoPricing = 0.0,
    normalCartPromoPricing = 0.0,
    bigCartPromoPricing = 0.0,
    hasLocationExtraCost = false,
    locationExtraCostAmount = 0.0,
    floorType = 0,
    hasVolumeExtraCost = false,
    volumeExtraCostAmount = 0.0,
    volumeExtraCost = 0,
    daysList = listOf(
        DeliveryMethod.Day(
            date = LocalDate.now(),
            timeSlots = listOf(timeSlotFixture)
        )
    ),
    paymentsList = listOf(
        DeliveryMethod.PaymentOption(
            methods = listOf(DeliveryMethod.PaymentOption.Method.CARD),
            type = DeliveryMethod.PaymentOption.Type.ONLINE
        )
    ),
    hasMobileParking = false,
    isMovingForThePlanet = false
)
