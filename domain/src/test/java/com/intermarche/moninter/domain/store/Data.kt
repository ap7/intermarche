package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.checkout.deliveries.deliveriesFixtures
import com.intermarche.moninter.domain.checkout.deliveries.deliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.deliveryTypeFixture
import com.intermarche.moninter.domain.checkout.deliveries.shippingMethodFixture
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.DeliveryCost
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

object Data {
    private val date2 = LocalDate.parse("2017-11-24", DateTimeFormatter.ISO_LOCAL_DATE)
    private val date3 = LocalDate.parse("2017-11-23", DateTimeFormatter.ISO_LOCAL_DATE)

    val store = Store(
        id = "storeId",
        storeCode = "07655",
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = null,
        address = Store.Address(
            address = "address",
            latLon = LatLon(0.0, 0.0),
            townLabel = "townLabel",
            postCode = "12345",
        ),
        services = emptyList(),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        distance = null,
        exceptionalDates = emptyList(),
        gasStation = Store.GasStation(true),
    )

    private val date1 = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE)

    val fullSlotsDay1 by lazy {
        DeliveryMethod.Day(
            date = date1,
            timeSlots = listOf(unavailableSlot1, fullSlot1, unavailableSlot2),
        )
    }

    val fullSlotsDay2 by lazy {
        DeliveryMethod.Day(
            date = date2,
            timeSlots = listOf(fullSlot2, fullSlot3, fullSlot4, fullSlot5),
        )
    }

    val availableSlotsDay by lazy {
        DeliveryMethod.Day(
            date = date3,
            timeSlots = listOf(availableSlot1, availableSlot2, availableSlot3),
        )
    }

    val mixedAvailabilitySlotsDay by lazy {
        DeliveryMethod.Day(
            date = date3,
            timeSlots = listOf(
                fullSlot2,
                fullSlot3,
                availableSlot2,
                fullSlot4,
                fullSlot5,
                availableSlot3,
            ),
        )
    }

    val unavailableSlot1 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date1, LocalTime.of(8, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
            id = 40010,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
            freeShipping = true,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val fullSlot1 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
            id = 40011,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.FULL,
            freeShipping = true,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val unavailableSlot2 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date1, LocalTime.of(14, 30), ZONE_ID_PARIS),
            id = 40012,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
            freeShipping = true,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val availableSlot1 by lazy {
        DeliveryMethod.TimeSlot(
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
    }

    val availableSlot2 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date3, LocalTime.of(12, 30), ZONE_ID_PARIS),
            id = 40057,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
            freeShipping = true,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val availableSlot3 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date3, LocalTime.of(12, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date3, LocalTime.of(14, 30), ZONE_ID_PARIS),
            id = 40058,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
            freeShipping = true,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val fullSlot2 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date2, LocalTime.of(9, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
            id = 23008784,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
            freeShipping = false,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }
    val fullSlot3 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
            id = 23008251,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.FULL,
            freeShipping = false,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }
    val fullSlot4 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
            id = 23008252,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.FULL,
            freeShipping = false,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val fullSlot5 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date2, LocalTime.of(17, 30), ZONE_ID_PARIS),
            id = 23008253,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.FULL,
            freeShipping = false,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val fullSlot6 by lazy {
        DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
            end = ZonedDateTime.of(date2, LocalTime.of(17, 30), ZONE_ID_PARIS),
            id = 23008254,
            fees = 5.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.FULL,
            freeShipping = false,
            rayonTimeSlots = emptyList(),
            minFees = null,
        )
    }

    val deliveryMethods = deliveriesFixtures.itmDeliveryMethods!!.copy(
        isDiscountActive = true,
        isLoyaltyActive = true,
        deliveryMethods = mapOf(
            Store.AccessMode.DRIVE24 to deliveryMethodFixture.deliveryTypeFixture(DeliveryType.DRIVE24),
            Store.AccessMode.SHIPPING to shippingMethodFixture,
            Store.AccessMode.DRIVE to deliveryMethodFixture.deliveryTypeFixture(DeliveryType.DRIVE),
            Store.AccessMode.PICKUP to deliveryMethodFixture.deliveryTypeFixture(DeliveryType.DRIVEPIETON),
        ),
    )

    val serviceProvider = ServiceProvider(
        id = "id",
        minFees = 0.0,
        privateData = "data",
        deliveryCost = DeliveryCost(
            locationFees = 0.0,
            volumeFees = 0.0,
            cost = 0.0,
            totalCost = 0.0,
        ),
    )

    val timeSlot = NextTimeSlot(
        timeSlot = DeliveryMethod.TimeSlot(
            start = ZonedDateTime.now(),
            end = ZonedDateTime.now().plusHours(2),
            id = 1223,
            fees = 1.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
            freeShipping = false, rayonTimeSlots = emptyList(),
            minFees = null,
        ),
        accessMode = Store.AccessMode.DRIVE,
    )
}
