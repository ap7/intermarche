package com.intermarche.moninter.data

import com.google.common.truth.Truth
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.data.store.Store.AccessMode
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.data.store.Store.Contact
import com.intermarche.moninter.data.store.Store.ECommerceService
import com.intermarche.moninter.data.store.Store.Service
import com.intermarche.moninter.data.store.toStore
import com.intermarche.moninter.network.store.StoreJson
import com.intermarche.moninter.network.store.StoreJson.OpeningDay
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StoreTest {
    private val dateFormatter = SimpleDateFormat("EEEE HH:mm dd/MM/yyyy", Locale.FRENCH)

    @Test
    fun should_map_storejson_to_store() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.Address(address = "AVENUE DE LORRAINE",
                                                              additionalAddress = "LE REPEROUX",
                                                              postCode = "87290",
                                                              latitude = 46.13396,
                                                              longitude = 1.27541,
                                                              townLabel = "CHATEAUPONSAC",
                                                              region = null),
                                  services = listOf(StoreJson.Service("bou", "Boucherie"),
                                                    StoreJson.Service("ess24", "Station service 24/24"),
                                                    StoreJson.Service("D", "Drive"),
                                                    StoreJson.Service("D24", "Drive 24")),
                                  contact = StoreJson.Contact(tel = "0555765758",
                                                              mail = "PDV50302@MOUSQUETAIRES.COM",
                                                              fax = "0555765900",
                                                              mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDay("lundi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("mardi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("mercredi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))))


        )

        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("Mardi 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Mardi 13:27 22/08/2017") }
        val store = storeJson.toStore(now.timeInMillis)

        Truth.assertThat(store).isEqualTo(
                Store(id = "50302",
                      tradeNameLabel = "Intermarche",
                      modelLabel = "Contact",
                      address = Address(address = "Avenue de lorraine",
                                        additionalAddress = "Le reperoux",
                                        postCode = "87290",
                                        latLon = LatLon(46.13396, 1.27541),
                                        townLabel = "Chateauponsac"),
                      services = listOf(Service("bou", "Boucherie"),
                                        Service("ess24", "Station service 24/24"),
                                        Service("D", "Drive"),
                                        Service("D24", "Drive 24")),
                      contact = Contact(tel = "0555765758",
                                        mail = "PDV50302@MOUSQUETAIRES.COM",
                                        fax = "0555765900",
                                        mobile = null),
                      distance = 22834,
                      eCommerceServices = listOf(ECommerceService(AccessMode.DRIVE), ECommerceService(AccessMode.DRIVE24)),
                      openingDays = linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                Pair("mardi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
                      openTill = closingTime.timeInMillis
                ))

    }

    @Test
    fun should_parse_opening_hours_when_multiple_time_slots() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.Address(address = "AVENUE DE LORRAINE",
                                                              additionalAddress = "LE REPEROUX",
                                                              postCode = "87290",
                                                              latitude = 46.13396,
                                                              longitude = 1.27541,
                                                              townLabel = "CHATEAUPONSAC",
                                                              region = null),
                                  services = listOf(StoreJson.Service("bou", "Boucherie"),
                                                    StoreJson.Service("ess24", "Station service 24/24"),
                                                    StoreJson.Service("D", "Drive"),
                                                    StoreJson.Service("D24", "Drive 24")),
                                  contact = StoreJson.Contact(tel = "0555765758",
                                                              mail = "PDV50302@MOUSQUETAIRES.COM",
                                                              fax = "0555765900",
                                                              mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDay("lundi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"), StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("mardi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"), StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("mercredi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("jeudi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"), StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("vendredi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"), StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("samedi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"), StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("dimanche", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"))))


        )

        val store = storeJson.toStore()

        Truth.assertThat(store.openingDays).isEqualTo(linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("mardi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                                  Pair("jeudi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("vendredi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("samedi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("dimanche", mutableListOf(Store.TimeSlot("08:00", "12:45")))))
    }

    @Test
    fun should_parse_opening_hours_when_same_day_time_slots_split() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.Address(address = "AVENUE DE LORRAINE",
                                                              additionalAddress = "LE REPEROUX",
                                                              postCode = "87290",
                                                              latitude = 46.13396,
                                                              longitude = 1.27541,
                                                              townLabel = "CHATEAUPONSAC",
                                                              region = null),
                                  services = listOf(StoreJson.Service("bou", "Boucherie"),
                                                    StoreJson.Service("ess24", "Station service 24/24"),
                                                    StoreJson.Service("D", "Drive"),
                                                    StoreJson.Service("D24", "Drive 24")),
                                  contact = StoreJson.Contact(tel = "0555765758",
                                                              mail = "PDV50302@MOUSQUETAIRES.COM",
                                                              fax = "0555765900",
                                                              mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDay("lundi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"))),
                                                       OpeningDay("lundi", mutableListOf(StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("mardi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"))),
                                                       OpeningDay("mardi", mutableListOf(StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("mercredi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("jeudi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"))),
                                                       OpeningDay("jeudi", mutableListOf(StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("vendredi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"))),
                                                       OpeningDay("vendredi", mutableListOf(StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("samedi", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"))),
                                                       OpeningDay("samedi", mutableListOf(StoreJson.TimeSlot("14:00", "19:45"))),
                                                       OpeningDay("dimanche", mutableListOf(StoreJson.TimeSlot("08:00", "12:45"))))


        )

        val store = storeJson.toStore()

        Truth.assertThat(store.openingDays).isEqualTo(linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("mardi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                                  Pair("jeudi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("vendredi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("samedi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("dimanche", mutableListOf(Store.TimeSlot("08:00", "12:45")))))
    }

    @Test
    fun should_parse_open_till_to_null_when_store_closed_for_that_day() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.Address(address = "AVENUE DE LORRAINE",
                                                              additionalAddress = "LE REPEROUX",
                                                              postCode = "87290",
                                                              latitude = 46.13396,
                                                              longitude = 1.27541,
                                                              townLabel = "CHATEAUPONSAC",
                                                              region = null),
                                  services = listOf(StoreJson.Service("bou", "Boucherie"),
                                                    StoreJson.Service("ess24", "Station service 24/24"),
                                                    StoreJson.Service("D", "Drive"),
                                                    StoreJson.Service("D24", "Drive 24")),
                                  contact = StoreJson.Contact(tel = "0555765758",
                                                              mail = "PDV50302@MOUSQUETAIRES.COM",
                                                              fax = "0555765900",
                                                              mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDay("lundi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("mardi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("mercredi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))))


        )

        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Jeudi 13:27 24/08/2017") }
        val store = storeJson.toStore(now.timeInMillis)

        Truth.assertThat(store.openTill).isNull()
    }

    @Test
    fun should_parse_open_till_to_null_when_no_opening_hours() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.Address(address = "AVENUE DE LORRAINE",
                                                              additionalAddress = "LE REPEROUX",
                                                              postCode = "87290",
                                                              latitude = 46.13396,
                                                              longitude = 1.27541,
                                                              townLabel = "CHATEAUPONSAC",
                                                              region = null),
                                  services = listOf(StoreJson.Service("bou", "Boucherie"),
                                                    StoreJson.Service("ess24", "Station service 24/24"),
                                                    StoreJson.Service("D", "Drive"),
                                                    StoreJson.Service("D24", "Drive 24")),
                                  contact = StoreJson.Contact(tel = "0555765758",
                                                              mail = "PDV50302@MOUSQUETAIRES.COM",
                                                              fax = "0555765900",
                                                              mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDay("lundi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("mardi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("mercredi", mutableListOf(StoreJson.TimeSlot("09:00", "20:00"))),
                                                       OpeningDay("jeudi", mutableListOf()))


        )

        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Jeudi 13:27 24/08/2017") }
        val store = storeJson.toStore(now.timeInMillis)

        Truth.assertThat(store.openTill).isNull()
    }


    @Test
    fun should_show_time_slots() {

        val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Address(address = "Avenue de lorraine",
                                            additionalAddress = "Le reperoux",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "Chateauponsac"),
                          services = listOf(Service("bou", "Boucherie"),
                                            Service("ess24", "Station service 24/24"),
                                            Service("D", "Drive"),
                                            Service("D24", "Drive 24")),
                          contact = Contact(tel = "0555765758",
                                            mail = "PDV50302@MOUSQUETAIRES.COM",
                                            fax = "0555765900",
                                            mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(ECommerceService(AccessMode.DRIVE), ECommerceService(AccessMode.DRIVE24)),
                          openingDays = linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("mardi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("jeudi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("vendredi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("samedi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("dimanche", mutableListOf(Store.TimeSlot("08:00", "12:45")))),
                          openTill = null

        )
        val msg = store.getTimeSlotsMsg(store.openingDays!!["mercredi"]!!)
        val expectedMsg = "09:00 - 20:00"

        Truth.assertThat(msg).isEqualTo(expectedMsg)
    }

    @Test
    fun should_show_time_slots_slash_separated() {

        val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Address(address = "Avenue de lorraine",
                                            additionalAddress = "Le reperoux",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "Chateauponsac"),
                          services = listOf(Service("bou", "Boucherie"),
                                            Service("ess24", "Station service 24/24"),
                                            Service("D", "Drive"),
                                            Service("D24", "Drive 24")),
                          contact = Contact(tel = "0555765758",
                                            mail = "PDV50302@MOUSQUETAIRES.COM",
                                            fax = "0555765900",
                                            mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(ECommerceService(AccessMode.DRIVE), ECommerceService(AccessMode.DRIVE24)),
                          openingDays = linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("mardi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("jeudi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("vendredi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("samedi", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("dimanche", mutableListOf(Store.TimeSlot("08:00", "12:45")))),
                          openTill = null

        )
        val msg = store.getTimeSlotsMsg(store.openingDays!!["lundi"]!!)
        val expectedMsg = "08:00 - 12:45 / 14:00 - 19:45"

        Truth.assertThat(msg).isEqualTo(expectedMsg)
    }

    @Test
    fun should_show_closed_msg() {

        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("Mardi 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Mardi 20:27 22/08/2017") }
        val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Address(address = "Avenue de lorraine",
                                            additionalAddress = "Le reperoux",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "Chateauponsac"),
                          services = listOf(Service("bou", "Boucherie"),
                                            Service("ess24", "Station service 24/24"),
                                            Service("D", "Drive"),
                                            Service("D24", "Drive 24")),
                          contact = Contact(tel = "0555765758",
                                            mail = "PDV50302@MOUSQUETAIRES.COM",
                                            fax = "0555765900",
                                            mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(ECommerceService(AccessMode.DRIVE), ECommerceService(AccessMode.DRIVE24)),
                          openingDays = linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("mardi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
                          openTill = closingTime.timeInMillis

        )
        val closedMsg = "Fermé"
        val openTillMsg = "Ouvert jusqu'à"
        val msg = store.getOpeningHoursMsg(now.timeInMillis, closedMsg, openTillMsg)


        Truth.assertThat(msg).isEqualTo(closedMsg)
    }

    @Test
    fun should_show_open_till_msg() {

        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("Mardi 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Mardi 19:59 22/08/2017") }
        val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Address(address = "Avenue de lorraine",
                                            additionalAddress = "Le reperoux",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "Chateauponsac"),
                          services = listOf(Service("bou", "Boucherie"),
                                            Service("ess24", "Station service 24/24"),
                                            Service("D", "Drive"),
                                            Service("D24", "Drive 24")),
                          contact = Contact(tel = "0555765758",
                                            mail = "PDV50302@MOUSQUETAIRES.COM",
                                            fax = "0555765900",
                                            mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(ECommerceService(AccessMode.DRIVE), ECommerceService(AccessMode.DRIVE24)),
                          openingDays = linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("mardi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
                          openTill = closingTime.timeInMillis

        )
        val closedMsg = "Fermé"
        val openTillMsg = "Ouvert jusqu'à"
        val expectedMsg = "$openTillMsg 20:00"
        val msg = store.getOpeningHoursMsg(now.timeInMillis, closedMsg, openTillMsg)


        Truth.assertThat(msg).isEqualTo(expectedMsg)
    }

    @Test
    fun should_show_closed_msg_when_no_closing_time_found() {

        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Jeudi 13:27 24/08/2017") }
        val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Address(address = "Avenue de lorraine",
                                            additionalAddress = "Le reperoux",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "Chateauponsac"),
                          services = listOf(Service("bou", "Boucherie"),
                                            Service("ess24", "Station service 24/24"),
                                            Service("D", "Drive"),
                                            Service("D24", "Drive 24")),
                          contact = Contact(tel = "0555765758",
                                            mail = "PDV50302@MOUSQUETAIRES.COM",
                                            fax = "0555765900",
                                            mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(ECommerceService(AccessMode.DRIVE), ECommerceService(AccessMode.DRIVE24)),
                          openingDays = linkedMapOf(Pair("lundi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("mardi", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("mercredi", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
                          openTill = null

        )
        val closedMsg = "Fermé"
        val openTillMsg = "Ouvert jusqu'à"
        val msg = store.getOpeningHoursMsg(now.timeInMillis, closedMsg, openTillMsg)

        Truth.assertThat(msg).isEqualTo(closedMsg)
    }
}