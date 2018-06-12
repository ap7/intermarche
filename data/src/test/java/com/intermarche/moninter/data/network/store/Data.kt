package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.store.StoreJson.CalendarJson
import com.intermarche.moninter.data.network.store.StoreJson.ContactJson
import com.intermarche.moninter.data.network.store.StoreJson.ECommerceJson
import com.intermarche.moninter.data.network.store.StoreJson.GeoIdentityJson
import com.intermarche.moninter.data.network.store.StoreJson.OpeningJson
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.OpeningDay
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime
import com.intermarche.moninter.data.network.product.Data as productData

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        private val chateauPonsac = StoreJson.AddressJson(address = "AVENUE DE LORRAINE",
                                                          additionalAddress = "LE REPEROUX",
                                                          postCode = "87290",
                                                          latitude = 46.13396,
                                                          longitude = 1.27541,
                                                          townLabel = "CHATEAUPONSAC")
        private val driveAnd24ECommerce = ECommerceJson(
                services = listOf(StoreJson.ServiceJson("bou", "Boucherie", url = null),
                                  StoreJson.ServiceJson("ess24", "Station service 24/24", url = null),
                                  StoreJson.ServiceJson("D", "Drive", url = null),
                                  StoreJson.ServiceJson("D24", "Drive 24", url = null)),
                deliveryModes = listOf("DRIVE", "CONSIGNE"),
                drive = true,
                isPrivate = false,
                isSatellite = false
        )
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
                                  geoIdentity = GeoIdentityJson("Nord", "1", "002", "FR")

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
                                                     geoIdentity = GeoIdentityJson("Nord", "1", "002", "FR")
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
                                                            geoIdentity = GeoIdentityJson("Nord", "1", "002", "FR")
        )


    }

    class Domain {
        val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Store.Address(address = "Avenue de lorraine",
                                                  additionalAddress = "Le reperoux",
                                                  postCode = "87290",
                                                  latLon = LatLon(46.13396, 1.27541),
                                                  townLabel = "Chateauponsac",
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
        )
    }
}
