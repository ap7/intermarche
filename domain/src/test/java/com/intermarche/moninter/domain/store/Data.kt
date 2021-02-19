package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.DeliveryCost
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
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
            tradeNameLabel = "tradeNameLabel",
            modelLabel = "modelLabel",
            contact = null,
            address = Store.Address(address = "address",
                                    latLon = LatLon(0.0, 0.0),
                                    townLabel = "townLabel",
                                    postCode = "12345"),
            services = emptyList(),
            eCommerceServices = emptyList(),
            openingDays = emptyList(),
            distance = null,
            exceptionalDates = emptyList()
    )

    private val date1 = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE)

    val fullSlotsDay1 by lazy {
        DeliveryMethod.Day(date = date1,
                           timeSlots = listOf(unavailableSlot1, fullSlot1, unavailableSlot2))
    }

    val fullSlotsDay2 by lazy {
        DeliveryMethod.Day(date = date2,
                           timeSlots = listOf(fullSlot2, fullSlot3, fullSlot4, fullSlot5))
    }

    val availableSlotsDay by lazy {
        DeliveryMethod.Day(date = date3,
                           timeSlots = listOf(availableSlot1, availableSlot2, availableSlot3))
    }

    val mixedAvailabilitySlotsDay by lazy {
        DeliveryMethod.Day(date = date3,
                           timeSlots = listOf(fullSlot2, fullSlot3, availableSlot2, fullSlot4, fullSlot5, availableSlot3))
    }

    val unavailableSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(8, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                id = 40010,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                freeShipping = true,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val fullSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                id = 40011,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = true,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val unavailableSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date1, LocalTime.of(14, 30), ZONE_ID_PARIS),
                                id = 40012,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                freeShipping = true,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val availableSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date3, LocalTime.of(8, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                id = 40056,
                                fees = 3.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                freeShipping = true,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val availableSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date3, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                id = 40057,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                freeShipping = true,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val availableSlot3 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date3, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date3, LocalTime.of(14, 30), ZONE_ID_PARIS),
                                id = 40058,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                freeShipping = true,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val fullSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(9, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                id = 23008784,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                freeShipping = false,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }
    val fullSlot3 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                id = 23008251,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }
    val fullSlot4 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                id = 23008252,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val fullSlot5 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(17, 30), ZONE_ID_PARIS),
                                id = 23008253,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val fullSlot6 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(17, 30), ZONE_ID_PARIS),
                                id = 23008254,
                                fees = 5.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false,
                                rayonTimeSlots = emptyList(),
                                minFees = null)
    }

    val drive24Option = DeliveryMethod(accessMode = Store.AccessMode.DRIVE24,
                                       deliveryType = Store.AccessMode.DRIVE24.value,
                                       serviceStatus = DeliveryMethod.ServiceStatus.ACTIVE,
                                       volumeFees = 0.0,
                                       locationFees = 0.0,
                                       minAmount = 40.0,
                                       firstDeliveryMsg = "",
                                       smallCartThreshold = 80,
                                       bigCartThreshold = 120,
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
                                       floorType = 1,
                                       hasVolumeExtraCost = true,
                                       volumeExtraCostAmount = 2.0,
                                       volumeExtraCost = 4,
                                       daysList = listOf(fullSlotsDay1, availableSlotsDay, mixedAvailabilitySlotsDay),
                                       paymentsList = listOf(),
                                       hasMobileParking = false,
                                       isMovingForThePlanet = false)
    val shippingOption = DeliveryMethod(accessMode = Store.AccessMode.SHIPPING,
                                        deliveryType = Store.AccessMode.SHIPPING.value,
                                        serviceStatus = DeliveryMethod.ServiceStatus.ACTIVE,
                                        volumeFees = 0.0,
                                        locationFees = 0.0,
                                        minAmount = 60.0,
                                        firstDeliveryMsg = "",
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
                                        hasLocationExtraCost = false,
                                        locationExtraCostAmount = 0.0,
                                        floorType = 0,
                                        hasVolumeExtraCost = true,
                                        volumeExtraCostAmount = 3.0,
                                        volumeExtraCost = 3,
                                        daysList = listOf(fullSlotsDay2, mixedAvailabilitySlotsDay, availableSlotsDay),
                                        paymentsList = listOf(),
                                        hasMobileParking = false,
                                        isMovingForThePlanet = false)

    val deliveryMethods = DeliveryMethods(isDiscountActive = true,
                                          isLoyaltyActive = true,
                                          deliveryMethods = mapOf(Store.AccessMode.DRIVE24 to drive24Option,
                                                                  Store.AccessMode.SHIPPING to shippingOption,
                                                                  Store.AccessMode.DRIVE to shippingOption.copy(accessMode = Store.AccessMode.DRIVE),
                                                                  Store.AccessMode.PICKUP to shippingOption.copy(accessMode = Store.AccessMode.PICKUP)))

    val serviceProvider = ServiceProvider(id = "id",
                                          minFees = 0.0,
                                          privateData = "data",
                                          deliveryCost = DeliveryCost(
                                                  locationFees = 0.0,
                                                  volumeFees = 0.0,
                                                  cost = 0.0,
                                                  totalCost = 0.0
                                          ))
}
