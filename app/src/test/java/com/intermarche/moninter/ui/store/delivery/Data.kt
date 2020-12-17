package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.DeliveryCost
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

class Data {

    val domain by lazy { Domain() }

    class Domain {
        private val date1 = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE)
        private val date2 = LocalDate.parse("2017-11-23", DateTimeFormatter.ISO_LOCAL_DATE)

        private val serviceProvider = ServiceProvider(id = "id",
                                                      minFees = 0.0,
                                                      privateData = "data",
                                                      deliveryCost = DeliveryCost(
                                                              locationFees = 0.0,
                                                              volumeFees = 0.0,
                                                              cost = 0.0,
                                                              totalCost = 0.0
                                                      ))

        val payment = DeliveryMethod.PaymentOption(
                method = DeliveryMethod.PaymentOption.Method.CARD,
                type = DeliveryMethod.PaymentOption.Type.ONLINE,
                isBlockingOrderAmount = false,
                maxOrderAmount = 9999.0,
                isBlockingFirstOrderAmount = false,
                maxFirstOrderAmount = 9999.0,
                isBlockingAlcoholOrderAmount = false,
                maxAlcoholOrderAmount = 9999.0,
                paymentCardsList = listOf(PaymentCard.CB,
                                          PaymentCard.VISA,
                                          PaymentCard.MASTERCARD))

        fun onlinePaymentWithMaxOrder(maxOrder: Double) = payment.copy(isBlockingOrderAmount = true, maxOrderAmount = maxOrder)

        private val day1 by lazy {
            DeliveryMethod.Day(date = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE),
                               timeSlots = mutableListOf(slot11, slot12, slot13))
        }

        private val day2 by lazy {
            DeliveryMethod.Day(date = date2,
                               timeSlots = mutableListOf(slot21, slot22, slot23))
        }

        val slot11 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(8, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                    id = 40010,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                    freeShipping = true,
                                    rayonTimeSlots = emptyList(),
                                    serviceProviders = listOf(serviceProvider))
        }

        private val slot12 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                    id = 40011,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.FULL,
                                    freeShipping = true,
                                    rayonTimeSlots = emptyList())
        }

        private val slot13 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(14, 30), ZONE_ID_PARIS),
                                    id = 40012,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = true,
                                    rayonTimeSlots = emptyList())
        }

        private val slot21 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(8, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date2, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                    id = 40056,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = true,
                                    rayonTimeSlots = emptyList())
        }

        private val slot22 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date2, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                    id = 40057,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = true,
                                    rayonTimeSlots = emptyList())
        }

        private val slot23 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date2, LocalTime.of(14, 30), ZONE_ID_PARIS),
                                    id = 40058,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = true,
                                    rayonTimeSlots = emptyList())
        }

        private val day3 by lazy {
            DeliveryMethod.Day(date = date1,
                               timeSlots = mutableListOf(slot31, slot32, slot33, slot34))
        }

        private val day4 by lazy {
            DeliveryMethod.Day(date = date2,
                               timeSlots = mutableListOf(slot41, slot42, slot43))
        }

        private val slot31 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(9, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                    id = 23008784,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                    freeShipping = false,
                                    rayonTimeSlots = emptyList())
        }
        private val slot32 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                    id = 23008251,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.FULL,
                                    freeShipping = false,
                                    rayonTimeSlots = emptyList())
        }
        private val slot33 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                    id = 23008252,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.FULL,
                                    freeShipping = false,
                                    rayonTimeSlots = emptyList())
        }

        private val slot34 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(17, 30), ZONE_ID_PARIS),
                                    id = 23008253,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = false,
                                    rayonTimeSlots = emptyList())
        }

        private val slot41 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(9, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                    id = 23024370,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = false,
                                    rayonTimeSlots = emptyList())
        }
        private val slot42 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                    id = 23023840,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = false,
                                    rayonTimeSlots = emptyList())
        }
        private val slot43 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                    id = 23023841,
                                    fees = 0.0,
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = false,
                                    rayonTimeSlots = emptyList())
        }

        val drive24Option = DeliveryMethod(accessMode = DRIVE24,
                                           deliveryType = "DRIVE24",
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
                                           volumeExtraCost = 1,
                                           daysList = listOf(day1, day2),
                                           paymentsList = listOf(payment),
                                           hasMobileParking = false,
                                           isMovingForThePlanet = false)
        val shippingOption = DeliveryMethod(accessMode = SHIPPING,
                                            deliveryType = "DOMICILE",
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
                                            volumeExtraCost = 1,
                                            daysList = listOf(day3, day4),
                                            paymentsList = listOf(payment),
                                            hasMobileParking = false,
                                            isMovingForThePlanet = false)

        val smsInfos = OrderPlacement.SmsInfos(optin = true, phoneNumber = "0712985212")

        val orderPlacement = OrderPlacement(storeId = "storeId",
                                            useCoupons = false,
                                            acceptsSubstitution = false,
                                            slotId = 1234,
                                            smsInfos = smsInfos,
                                            usingLoyalty = 0.0,
                                            discountCode = null,
                                            nif = null,
                                            deliveryMethod = "DRIVE",
                                            orderTypeId = "COMMANDE",
                                            paymentType = DeliveryMethod.PaymentOption.Type.TERMINAL)
    }
}
