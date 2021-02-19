package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson
import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }


    class Domain {
        private val date1 = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE)
        private val date2 = LocalDate.parse("2017-11-23", DateTimeFormatter.ISO_LOCAL_DATE)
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

        val day1 by lazy {
            DeliveryMethod.Day(date = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE),
                               timeSlots = mutableListOf(slot11, slot12, slot13))
        }

        private val day2 by lazy {
            DeliveryMethod.Day(date = date2,
                               timeSlots = mutableListOf(slot21, slot22, slot23))
        }

        private val slot11 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(8, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                    id = 40010,
                                    fees = 0.0,
                                    serviceProviders = emptyList(),
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                    freeShipping = true,
                                    rayonTimeSlots = emptyList(),
                                    minFees = null)
        }

        private val slot12 by lazy {
            DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                    end = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                    id = 40011,
                                    fees = 0.0,
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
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
                                    minFees = null,
                                    serviceProviders = emptyList(),
                                    type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                    status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                    freeShipping = false)
        }

        val drive24Option = DeliveryMethod(accessMode = DRIVE24,
                                           deliveryType = DRIVE24.value,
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
                                           volumeExtraCost = 20,
                                           daysList = listOf(day1, day2),
                                           paymentsList = listOf(payment),
                                           hasMobileParking = false,
                                           isMovingForThePlanet = false)
        val shippingOption = DeliveryMethod(accessMode = SHIPPING,
                                            deliveryType = SHIPPING.value,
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
                                            volumeExtraCost = 20,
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
                                            deliveryMethod = DRIVE.value,
                                            orderTypeId = "COMMANDE",
                                            paymentType = DeliveryMethod.PaymentOption.Type.TERMINAL)
    }

    class Json {

        val responseOrder by lazy { OrderResponseJson("1234", url = "url") }

        val responseCheckout by lazy {
            StoreDeliveryJson(isLoyaltyActive = true,
                              isDiscountActive = true,
                              drive = null,
                              drive24 = responseDrive24,
                              shipping = responseShipping,
                              pickup = null)
        }

        val responseCheckoutWithZeroDeleiveryOption by lazy {
            StoreDeliveryJson(isLoyaltyActive = true,
                              isDiscountActive = true,
                              drive = null,
                              drive24 = null,
                              shipping = null,
                              pickup = null)
        }

        val responseDrive24 by lazy {
            DeliveryMethodJson(serviceStatus = "ACTIF",
                               deliveryType = DRIVE24.value,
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
                               volumeExtraCost = 20,
                               daysList = listOf(day1, day2),
                               paymentsList = listOf(payment1),
                               hasMobileParking = false,
                               serviceProviderMetaDataJson = null,
                               isMovingForThePlanet = false)
        }

        val responseShipping by lazy {
            DeliveryMethodJson(serviceStatus = "ACTIF",
                               deliveryType = SHIPPING.value,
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
                               volumeExtraCost = 20,
                               daysList = listOf(day3, day4),
                               paymentsList = listOf(payment1),
                               hasMobileParking = null,
                               serviceProviderMetaDataJson = null,
                               isMovingForThePlanet = false)
        }

        val day1 by lazy {
            DeliveryMethodJson.DayJson(date = "2017-11-22",
                                       timeSlots = mutableListOf(slot11, slot12, slot13))
        }

        private val day2 by lazy {
            DeliveryMethodJson.DayJson(date = "2017-11-23",
                                       timeSlots = mutableListOf(slot21, slot22, slot23))
        }

        private val slot11 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "08:30",
                                            end = "10:30",
                                            id = 40010,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "INDISPONIBLE",
                                            freeShipping = true, rayonJson = emptyList())
        }

        private val slot12 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "10:30",
                                            end = "12:30",
                                            id = 40011,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "COMPLET",
                                            freeShipping = true,
                                            rayonJson = emptyList())
        }

        private val slot13 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "12:30",
                                            end = "14:30",
                                            id = 40012,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = true,
                                            rayonJson = emptyList())
        }

        private val slot21 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "08:30",
                                            end = "10:30",
                                            id = 40056,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = true,
                                            rayonJson = emptyList())
        }

        private val slot22 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "10:30",
                                            end = "12:30",
                                            id = 40057,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = true,
                                            rayonJson = emptyList())
        }

        private val slot23 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "12:30",
                                            end = "14:30",
                                            id = 40058,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = true)
        }

        val payment1 by lazy {
            DeliveryMethodJson.PaymentOptionJson(
                    paymentMethod = "CB",
                    type = "EN_LIGNE",
                    isBlockingOrderAmount = false,
                    maxOrderAmount = 9999.0,
                    isBlockingFirstOrderAmount = false,
                    maxFirstOrderAmount = 9999.0,
                    isBlockingAlcoholOrderAmount = false,
                    maxAlcoholOrderAmount = 9999.0,
                    paymentCardsList = listOf("CB",
                                              "VISA",
                                              "EUROCARD_MASTERCARD"))

        }

        private val day3 by lazy {
            DeliveryMethodJson.DayJson(date = "2017-11-22",
                                       timeSlots = mutableListOf(slot31, slot32, slot33, slot34))
        }

        private val day4 by lazy {
            DeliveryMethodJson.DayJson(date = "2017-11-23",
                                       timeSlots = mutableListOf(slot41, slot42, slot43))
        }

        private val slot31 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "09:30",
                                            end = "11:30",
                                            id = 23008784,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "INDISPONIBLE",
                                            freeShipping = false,
                                            rayonJson = emptyList())
        }
        private val slot32 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "11:30",
                                            end = "13:30",
                                            id = 23008251,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "COMPLET",
                                            freeShipping = false,
                                            rayonJson = emptyList())
        }
        private val slot33 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "13:30",
                                            end = "15:30",
                                            id = 23008252,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "COMPLET",
                                            freeShipping = false,
                                            rayonJson = emptyList())
        }

        private val slot34 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "15:30",
                                            end = "17:30",
                                            id = 23008253,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = false,
                                            rayonJson = emptyList())
        }

        private val slot41 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "09:30",
                                            end = "11:30",
                                            id = 23024370,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = false,
                                            rayonJson = emptyList())
        }
        private val slot42 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "11:30",
                                            end = "13:30",
                                            id = 23023840,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = false)
        }
        private val slot43 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "13:30",
                                            end = "15:30",
                                            id = 23023841,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = false)
        }
    }

}


