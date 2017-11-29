package com.intermarche.moninter.network.store

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.store.StoreJson
import com.intermarche.moninter.data.network.store.StoreJson.OpeningDayJson
import com.intermarche.moninter.data.network.store.StoreJson.TimeSlotJson
import com.intermarche.moninter.data.network.store.toStore
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.Store.Service
import com.intermarche.moninter.domain.store.getOpeningHoursMsg
import com.intermarche.moninter.domain.store.getTimeSlotsMsg
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StoreTest {
    private val dateFormatter = SimpleDateFormat("EEEE HH:mm dd/MM/yyyy", Locale.ENGLISH)

    @Test
    fun should_map_storejson_to_store() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.AddressJson(address = "AVENUE DE LORRAINE",
                                                                  additionalAddress = "LE REPEROUX",
                                                                  postCode = "87290",
                                                                  latitude = 46.13396,
                                                                  longitude = 1.27541,
                                                                  townLabel = "CHATEAUPONSAC",
                                                                  region = null),
                                  services = listOf(StoreJson.ServiceJson("bou", "Boucherie"),
                                                    StoreJson.ServiceJson("ess24", "Station service 24/24"),
                                                    StoreJson.ServiceJson("D", "Drive"),
                                                    StoreJson.ServiceJson("D24", "Drive 24")),
                                  contact = StoreJson.ContactJson(tel = "0555765758",
                                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                                  fax = "0555765900",
                                                                  mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDayJson("monday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("tuesday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("wednesday", mutableListOf(TimeSlotJson("09:00", "20:00"))))


        )

        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("tuesday 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("tuesday 13:27 22/08/2017") }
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
                      openingDays = linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                Pair("tuesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
                      openTill = closingTime.timeInMillis
                ))

    }

    @Test
    fun should_parse_opening_hours_when_multiple_time_slots() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.AddressJson(address = "AVENUE DE LORRAINE",
                                                                  additionalAddress = "LE REPEROUX",
                                                                  postCode = "87290",
                                                                  latitude = 46.13396,
                                                                  longitude = 1.27541,
                                                                  townLabel = "CHATEAUPONSAC",
                                                                  region = null),
                                  services = listOf(StoreJson.ServiceJson("bou", "Boucherie"),
                                                    StoreJson.ServiceJson("ess24", "Station service 24/24"),
                                                    StoreJson.ServiceJson("D", "Drive"),
                                                    StoreJson.ServiceJson("D24", "Drive 24")),
                                  contact = StoreJson.ContactJson(tel = "0555765758",
                                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                                  fax = "0555765900",
                                                                  mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDayJson("monday", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("tuesday", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("wednesday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("thursday", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("friday", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("saturday", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("sunday", mutableListOf(TimeSlotJson("08:00", "12:45"))))


        )

        val store = storeJson.toStore()

        Truth.assertThat(store.openingDays).isEqualTo(linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("tuesday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                                  Pair("thursday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("friday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("saturday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("sunday", mutableListOf(Store.TimeSlot("08:00", "12:45")))))
    }

    @Test
    fun should_parse_opening_hours_when_same_day_time_slots_split() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.AddressJson(address = "AVENUE DE LORRAINE",
                                                                  additionalAddress = "LE REPEROUX",
                                                                  postCode = "87290",
                                                                  latitude = 46.13396,
                                                                  longitude = 1.27541,
                                                                  townLabel = "CHATEAUPONSAC",
                                                                  region = null),
                                  services = listOf(StoreJson.ServiceJson("bou", "Boucherie"),
                                                    StoreJson.ServiceJson("ess24", "Station service 24/24"),
                                                    StoreJson.ServiceJson("D", "Drive"),
                                                    StoreJson.ServiceJson("D24", "Drive 24")),
                                  contact = StoreJson.ContactJson(tel = "0555765758",
                                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                                  fax = "0555765900",
                                                                  mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDayJson("monday", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("monday", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("tuesday", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("tuesday", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("wednesday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("thursday", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("thursday", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("friday", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("friday", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("saturday", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("saturday", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("sunday", mutableListOf(TimeSlotJson("08:00", "12:45"))))


        )

        val store = storeJson.toStore()

        Truth.assertThat(store.openingDays).isEqualTo(linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("tuesday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                                  Pair("thursday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("friday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("saturday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                                  Pair("sunday", mutableListOf(Store.TimeSlot("08:00", "12:45")))))
    }

    @Test
    fun should_parse_open_till_to_null_when_store_closed_for_that_day() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.AddressJson(address = "AVENUE DE LORRAINE",
                                                                  additionalAddress = "LE REPEROUX",
                                                                  postCode = "87290",
                                                                  latitude = 46.13396,
                                                                  longitude = 1.27541,
                                                                  townLabel = "CHATEAUPONSAC",
                                                                  region = null),
                                  services = listOf(StoreJson.ServiceJson("bou", "Boucherie"),
                                                    StoreJson.ServiceJson("ess24", "Station service 24/24"),
                                                    StoreJson.ServiceJson("D", "Drive"),
                                                    StoreJson.ServiceJson("D24", "Drive 24")),
                                  contact = StoreJson.ContactJson(tel = "0555765758",
                                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                                  fax = "0555765900",
                                                                  mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDayJson("monday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("tuesday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("wednesday", mutableListOf(TimeSlotJson("09:00", "20:00"))))


        )

        val now = Calendar.getInstance().apply { time = dateFormatter.parse("thursday 13:27 24/08/2017") }
        val store = storeJson.toStore(now.timeInMillis)

        Truth.assertThat(store.openTill).isNull()
    }

    @Test
    fun should_parse_open_till_to_null_when_no_opening_hours() {

        val storeJson = StoreJson(pos = "50302",
                                  tradeNameLabel = "INTERMARCHE",
                                  modelLabel = "CONTACT",
                                  address = StoreJson.AddressJson(address = "AVENUE DE LORRAINE",
                                                                  additionalAddress = "LE REPEROUX",
                                                                  postCode = "87290",
                                                                  latitude = 46.13396,
                                                                  longitude = 1.27541,
                                                                  townLabel = "CHATEAUPONSAC",
                                                                  region = null),
                                  services = listOf(StoreJson.ServiceJson("bou", "Boucherie"),
                                                    StoreJson.ServiceJson("ess24", "Station service 24/24"),
                                                    StoreJson.ServiceJson("D", "Drive"),
                                                    StoreJson.ServiceJson("D24", "Drive 24")),
                                  contact = StoreJson.ContactJson(tel = "0555765758",
                                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                                  fax = "0555765900",
                                                                  mobile = null),
                                  distance = 22834,
                                  eCommerceServices = listOf("D", "D24"),
                                  openingDays = listOf(OpeningDayJson("monday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("tuesday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("wednesday", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("thursday", mutableListOf()))


        )

        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Thursday 13:27 24/08/2017") }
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
                          openingDays = linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("tuesday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("thursday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("friday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("saturday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("sunday", mutableListOf(Store.TimeSlot("08:00", "12:45")))),
                          openTill = null

        )
        val msg = store.getTimeSlotsMsg(store.openingDays!!["wednesday"]!!)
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
                          openingDays = linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("tuesday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("thursday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("friday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("saturday", mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))),
                                                    Pair("sunday", mutableListOf(Store.TimeSlot("08:00", "12:45")))),
                          openTill = null

        )
        val msg = store.getTimeSlotsMsg(store.openingDays!!["monday"]!!)
        val expectedMsg = "08:00 - 12:45 / 14:00 - 19:45"

        Truth.assertThat(msg).isEqualTo(expectedMsg)
    }

    @Test
    fun should_show_closed_msg() {

        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:27 22/08/2017") }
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
                          openingDays = linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("tuesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
                          openTill = closingTime.timeInMillis

        )
        val closedMsg = "Fermé"
        val openTillMsg = "Ouvert jusqu'à"
        val msg = store.getOpeningHoursMsg(now.timeInMillis, closedMsg, openTillMsg)


        Truth.assertThat(msg).isEqualTo(closedMsg)
    }

    @Test
    fun should_show_open_till_msg() {

        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("tuesday 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("tuesday 19:59 22/08/2017") }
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
                          openingDays = linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("tuesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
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

        val now = Calendar.getInstance().apply { time = dateFormatter.parse("thursday 13:27 24/08/2017") }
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
                          openingDays = linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("tuesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00")))),
                          openTill = null

        )
        val closedMsg = "Fermé"
        val openTillMsg = "Ouvert jusqu'à"
        val msg = store.getOpeningHoursMsg(now.timeInMillis, closedMsg, openTillMsg)

        Truth.assertThat(msg).isEqualTo(closedMsg)
    }
}