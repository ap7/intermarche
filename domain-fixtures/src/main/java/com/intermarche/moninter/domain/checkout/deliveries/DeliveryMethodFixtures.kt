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

val timeSlotFixtureLegacy = DeliveryMethod.TimeSlot(
    start = ZonedDateTime.of(date3, LocalTime.of(8, 30), ZONE_ID_PARIS),
    end = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
    id = 40056,
    fees = 3.0,
    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
    freeShipping = true,
    rayonTimeSlots = emptyList(),
    minFees = null,
)

val timeSlotFixture = Deliveries.TimeSlot(
    start = ZonedDateTime.of(date3, LocalTime.of(8, 30), ZONE_ID_PARIS),
    end = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
    id = 40056,
    minCosts = null,
    deliveryCosts = listOf(
        Deliveries.DeliveryCosts(
            cost = 3.0,
            volumeCost = null,
            housingCost = null,
            totalCost = 3.0,
        ),
    ),
    available = true,
)

fun Deliveries.TimeSlot.unavailableFixture() = copy(available = false)

fun Deliveries.TimeSlot.costsFixtures(
    totalCost: Double = 0.0,
    cost: Double = 0.0,
    volumeCost: Double? = null,
    housingCost: Double? = null,
) = copy(
    deliveryCosts = listOf(
        Deliveries.DeliveryCosts(
            cost = cost,
            volumeCost = volumeCost,
            housingCost = housingCost,
            totalCost = totalCost,
        ),
    ),
)

val deliveryMethodFixture = DeliveryMethod(
    accessMode = Store.AccessMode.DRIVE,
    deliveryType = DeliveryType.DRIVE,
    serviceStatus = null,
    volumeFees = 0.0,
    locationFees = 0.0,
    minAmount = 40.0,
    maxVolume = null,
    firstDeliveryMsg = "",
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
            timeSlots = listOf(timeSlotFixtureLegacy),
        ),
    ),
    days = listOf(
        Deliveries.Day(
            date = LocalDate.now(),
            timeSlots = listOf(timeSlotFixture),
        ),
    ),
    paymentsList = listOf(
        DeliveryMethod.PaymentOption(
            methods = listOf(DeliveryMethod.PaymentOption.Method.CARD),
            type = DeliveryMethod.PaymentOption.Type.ONLINE,
        ),
    ),
    hasMobileParking = false,
    isMovingForThePlanet = false,
    pickupAddress = null,
    shippingAddress = null,
)

val shippingMethodFixture = deliveryMethodFixture
    .deliveryTypeFixture(DeliveryType.DOMICILE)
    .minAmountFixture(40.0)
    .copy(
        smallCartThreshold = 80,
        bigCartThreshold = 180,
        smallCartNormalPricing = 7.9,
        normalCartNormalPricing = 5.9,
        bigCartNormalPricing = 0.0,
        smallCartIncreasedPricing = 14.9,
        normalCartIncreasedPricing = 7.9,
        bigCartIncreasedPricing = 0.0,
        smallCartPromoPricing = 7.9,
        normalCartPromoPricing = 5.9,
        bigCartPromoPricing = 0.0,
        hasVolumeExtraCost = true,
        volumeExtraCostAmount = 3.0,
        volumeExtraCost = 3,
    )

fun DeliveryMethod.minAmountFixture(minAmount: Double) = copy(minAmount = minAmount)

fun DeliveryMethod.deliveryTypeFixture(deliveryType: DeliveryType) = copy(
    deliveryType = deliveryType,
    accessMode = deliveryType.toAccessMode(),
)

fun DeliveryMethod.timeSlotsFixtures(timeSlots: List<Deliveries.TimeSlot>) = copy(
    days = listOf(
        Deliveries.Day(
            date = LocalDate.now(),
            timeSlots = timeSlots,
        ),
    ),
)

fun DeliveryMethod.housingExtraCostsFixture(
    hasLocationExtraCost: Boolean,
    locationExtraCostAmount: Double = 0.0,
    floorType: Int = 0,
) = copy(
    hasLocationExtraCost = hasLocationExtraCost,
    locationExtraCostAmount = locationExtraCostAmount,
    floorType = floorType,
)

fun DeliveryMethod.volumeExtraCostsFixture(
    hasVolumeExtraCost: Boolean,
    volumeExtraCostAmount: Double = 0.0,
    volumeExtraCost: Int = 0,
) = copy(
    hasVolumeExtraCost = hasVolumeExtraCost,
    volumeExtraCostAmount = volumeExtraCostAmount,
    volumeExtraCost = volumeExtraCost,
)
