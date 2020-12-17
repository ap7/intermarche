package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.store.StoreJson.CalendarJson
import com.intermarche.moninter.data.network.store.StoreJson.ConfigurationStoreJson
import com.intermarche.moninter.data.network.store.StoreJson.ContactJson
import com.intermarche.moninter.data.network.store.StoreJson.ECommerceJson
import com.intermarche.moninter.data.network.store.StoreJson.GeoIdentityJson
import com.intermarche.moninter.data.network.store.StoreJson.OpeningJson
import com.intermarche.moninter.data.network.store.StoreJson.StoreNewsJson
import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson
import com.intermarche.moninter.data.network.store.delivery.NextTimeSlotJson
import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.PeriodType.NORMAL
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.AVAILABLE
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import com.intermarche.moninter.data.network.product.Data as productData
import com.intermarche.moninter.domain.store.Store.GeoIdentity


class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        private val chateauPonsac = StoreJson.AddressJson(address = "Avenue de Lorraine",
                                                          additionalAddress = "Le Reperoux",
                                                          postCode = "87290",
                                                          latitude = 46.13396,
                                                          longitude = 1.27541,
                                                          townLabel = "Châteauponsac",
                                                          typeAddress = 1)
        val driveAnd24ECommerce = ECommerceJson(
                services = listOf(StoreJson.ServiceJson("bou", "Boucherie", url = null),
                                  StoreJson.ServiceJson("ess24", "Station service 24/24", url = null),
                                  StoreJson.ServiceJson("D", "Drive", url = null),
                                  StoreJson.ServiceJson("D24", "Drive 24", url = null)),
                deliveryModes = listOf("DRIVE", "CONSIGNE"),
                drive = true,
                isPrivate = false,
                isSatellite = false
        )
        val emptyNewsJson = ConfigurationStoreJson(emptyList())
        val newsJsonPriority = StoreNewsJson(
                beginDate = "2017-05-04T00:00:00.000+0000",
                isActive = true,
                highestPriority = true,
                weighting = 1,
                news = "test message priority",
                endDate = null)
        val newsJson1 = StoreNewsJson(beginDate = "2017-05-04T00:00:00.000+0000",
                                      isActive = true,
                                      highestPriority = false,
                                      weighting = 1,
                                      news = "test message 1",
                                      endDate = null)
        val newsJson2 = StoreNewsJson(beginDate = "2017-05-04T00:00:00.000+0000",
                                      isActive = true,
                                      highestPriority = false,
                                      weighting = 1,
                                      news = "test message 1",
                                      endDate = null)
        val newsJsonOutDate = StoreNewsJson(beginDate = "2017-05-04T00:00:00.000+0000",
                                            isActive = true,
                                            highestPriority = false,
                                            weighting = 1,
                                            news = "test message 1",
                                            endDate = "2017-05-04T01:00:00.000+0000")
        val newsJsonDisabled = StoreNewsJson(beginDate = "2017-05-04T00:00:00.000+0000",
                                             isActive = false,
                                             highestPriority = false,
                                             weighting = 1,
                                             news = "test message 1",
                                             endDate = null)
        private val contacts = listOf(
                ContactJson("1", "telephone", "0555765758"),
                ContactJson("2", "fax", "0555765900"),
                ContactJson("3", "mail", "PDV50302@MOUSQUETAIRES.COM"),
                ContactJson("4", "site", "www.ppp.com")
        )
        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  addresses = listOf(chateauPonsac),
                                  eCommerce = driveAnd24ECommerce,
                                  contacts = contacts,
                                  distance = 22834,
                                  calendar = CalendarJson(
                                          openings = listOf(
                                                  OpeningJson(daysRepresentation = "1110000", startHour = "09:00", endHour = "20:00")
                                          ),
                                          exceptionalDates = emptyList()
                                  ),
                                  geoIdentity = GeoIdentityJson("Nord", "1", "002", "FR"),
                                  isPhysical = true

        )

        val multipleSlotsPerDayStoreJson = StoreJson(pos = "50302",
                                                     tradeNameLabel = "INTERMARCHE",
                                                     modelLabel = "CONTACT",
                                                     addresses = listOf(chateauPonsac),
                                                     eCommerce = driveAnd24ECommerce,
                                                     contacts = contacts,
                                                     distance = 22834,
                                                     calendar = CalendarJson(
                                                             openings = listOf(
                                                                     OpeningJson("1101111", "08:00", "12:45"),
                                                                     OpeningJson("1101110", "14:00", "19:45"),
                                                                     OpeningJson("0010000", "09:00", "20:00")),
                                                             exceptionalDates = emptyList()
                                                     ),
                                                     geoIdentity = GeoIdentityJson("Nord", "1", "002", "FR"),
                                                     isPhysical = true
        )

        val sameDayMultipleSlotEntriesStoreJson = StoreJson(pos = "50302",
                                                            tradeNameLabel = "INTERMARCHE",
                                                            modelLabel = "CONTACT",
                                                            addresses = listOf(chateauPonsac),
                                                            eCommerce = driveAnd24ECommerce,
                                                            contacts = contacts,
                                                            distance = 22834,
                                                            calendar = CalendarJson(
                                                                    openings = listOf(
                                                                            OpeningJson("1101111", "08:00", "12:45"),
                                                                            OpeningJson("1101110", "14:00", "19:45"),
                                                                            OpeningJson("0010000", "09:00", "20:00")
                                                                    ),
                                                                    exceptionalDates = emptyList()
                                                            ),
                                                            geoIdentity = GeoIdentityJson("Nord", "1", "002", "FR"),
                                                            isPhysical = true
        )

        val responseOrder by lazy { OrderResponseJson("1234", "url") }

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
                               deliveryType = "DRIVE24",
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
                               isMovingForThePlanet = false)
        }

        val responseShipping by lazy {
            DeliveryMethodJson(serviceStatus = "ACTIF",
                               deliveryType = "DOMICILE",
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
                               isMovingForThePlanet = false)
        }

        private val day1 by lazy {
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
                                            freeShipping = true,
                                            rayonJson = emptyList())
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
                                            freeShipping = true)
        }

        private val slot22 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "10:30",
                                            end = "12:30",
                                            id = 40057,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = true)
        }

        val slot23 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "12:30",
                                            end = "14:30",
                                            id = 40058,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = true)
        }

        private val payment1 by lazy {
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
                                              "MASTERCARD"))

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
                                            freeShipping = false)
        }
        private val slot32 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "11:30",
                                            end = "13:30",
                                            id = 23008251,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "COMPLET",
                                            freeShipping = false)
        }
        private val slot33 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "13:30",
                                            end = "15:30",
                                            id = 23008252,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "COMPLET",
                                            freeShipping = false)
        }

        private val slot34 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "15:30",
                                            end = "17:30",
                                            id = 23008253,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = false)
        }

        private val slot41 by lazy {
            DeliveryMethodJson.TimeSlotJson(start = "09:30",
                                            end = "11:30",
                                            id = 23024370,
                                            fees = 0.0,
                                            type = "NORMALE",
                                            status = "DISPONIBLE",
                                            freeShipping = false)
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

        val nextSlotJson by lazy {
            NextTimeSlotJson("2018-01-01", slot11, "DRIVE")
        }

    }

    class Domain {
        val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Store.Address(address = "Avenue de Lorraine",
                                                  additionalAddress = "Le Reperoux",
                                                  postCode = "87290",
                                                  latLon = LatLon(46.13396, 1.27541),
                                                  townLabel = "Châteauponsac",
                                                  region = "Nord"),
                          services = listOf(Store.Service("bou", "Boucherie"),
                                            Store.Service("ess24", "Station service 24/24"),
                                            Store.Service("D", "Drive"),
                                            Store.Service("D24", "Drive 24")),
                          contact = Store.Contact(tel = "0555765758",
                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                  fax = "0555765900",
                                                  web = "www.ppp.com"),
                          distance = 22834,
                          eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE), Store.ECommerceService(Store.AccessMode.DRIVE24)),
                          openingDays = listOf(OpeningDay(MONDAY, mutableListOf(Store.TimeSlot(LocalTime.parse("09:00"), LocalTime.parse("20:00")))),
                                               OpeningDay(TUESDAY, mutableListOf(Store.TimeSlot(LocalTime.parse("09:00"), LocalTime.parse("20:00")))),
                                               OpeningDay(WEDNESDAY, mutableListOf(Store.TimeSlot(LocalTime.parse("09:00"), LocalTime.parse("20:00")))))
                          , geoIdentity = GeoIdentity(region = "Nord", departmentCode = "1", department = "002", countryCode = "FR"), exceptionalDates = emptyList())

        val date = LocalDate.of(2018, 1, 1)
        val nextSlot: NextTimeSlot = NextTimeSlot(TimeSlot(date.atTime(11, 0).atZone(ZONE_ID_PARIS), date.atTime(12, 0).atZone(ZONE_ID_PARIS), 1, 0.0, 0.0, emptyList(), NORMAL, AVAILABLE, emptyList(), true), SHIPPING)

    }
}
