package com.intermarche.moninter.data.network.store

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.store.StoreJson.OpeningDayJson
import com.intermarche.moninter.data.network.store.StoreJson.TimeSlotJson
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.Service
import org.junit.Before
import org.junit.Test
import org.threeten.bp.DayOfWeek.FRIDAY
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.SATURDAY
import org.threeten.bp.DayOfWeek.SUNDAY
import org.threeten.bp.DayOfWeek.THURSDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime
import java.text.SimpleDateFormat
import java.util.Locale

class MappingTest {
    private val dateFormatter = SimpleDateFormat("EEEE HH:mm dd/MM/yyyy", Locale.ENGLISH)
    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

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
                                  openingDays = listOf(OpeningDayJson("MONDAY", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("TUESDAY", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("WEDNESDAY", mutableListOf(TimeSlotJson("09:00", "20:00"))))


        )

        val store = storeJson.toStore()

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
                      openingDays = listOf(OpeningDay(MONDAY, listOf(ts("09:00", "20:00"))),
                                           OpeningDay(TUESDAY, listOf(ts("09:00", "20:00"))),
                                           OpeningDay(WEDNESDAY, listOf(ts("09:00", "20:00"))))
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
                                  openingDays = listOf(OpeningDayJson("MONDAY", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("TUESDAY", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("WEDNESDAY", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("THURSDAY", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("FRIDAY", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("SATURDAY", mutableListOf(TimeSlotJson("08:00", "12:45"), TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("SUNDAY", mutableListOf(TimeSlotJson("08:00", "12:45"))))


        )

        val store = storeJson.toStore()

        Truth.assertThat(store.openingDays).isEqualTo(listOf(OpeningDay(MONDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(TUESDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(WEDNESDAY, mutableListOf(ts("09:00", "20:00"))),
                                                             OpeningDay(THURSDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(FRIDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(SATURDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(SUNDAY, mutableListOf(ts("08:00", "12:45")))))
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
                                  openingDays = listOf(OpeningDayJson("MONDAY", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("MONDAY", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("TUESDAY", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("TUESDAY", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("WEDNESDAY", mutableListOf(TimeSlotJson("09:00", "20:00"))),
                                                       OpeningDayJson("THURSDAY", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("THURSDAY", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("FRIDAY", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("FRIDAY", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("SATURDAY", mutableListOf(TimeSlotJson("08:00", "12:45"))),
                                                       OpeningDayJson("SATURDAY", mutableListOf(TimeSlotJson("14:00", "19:45"))),
                                                       OpeningDayJson("SUNDAY", mutableListOf(TimeSlotJson("08:00", "12:45"))))


        )

        val store = storeJson.toStore()

        Truth.assertThat(store.openingDays).isEqualTo(listOf(OpeningDay(MONDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(TUESDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(WEDNESDAY, mutableListOf(ts("09:00", "20:00"))),
                                                             OpeningDay(THURSDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(FRIDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(SATURDAY, mutableListOf(ts("08:00", "12:45"), ts("14:00", "19:45"))),
                                                             OpeningDay(SUNDAY, mutableListOf(ts("08:00", "12:45")))))


    }

}

private fun ts(start: String, end: String) = Store.TimeSlot(LocalTime.parse(start), LocalTime.parse(end))

private val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Address(address = "Avenue de lorraine",
                                            additionalAddress = "Le reperoux",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "Chateauponsac",
                                            region = "Paris"),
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
                          openingDays = listOf(OpeningDay(MONDAY, listOf(ts("09:00", "20:00"))),
                                               OpeningDay(TUESDAY, listOf(ts("09:00", "20:00"))),
                                               OpeningDay(WEDNESDAY, listOf(ts("09:00", "20:00"))))
)
