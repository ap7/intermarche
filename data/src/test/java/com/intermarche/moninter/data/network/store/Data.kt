package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.store.StoreDetailsJson.ScheduleJson
import com.intermarche.moninter.data.network.store.StoreDetailsJson.StoreDetailsServiceJson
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
                                  openingDays = listOf(StoreJson.OpeningDayJson("monday", mutableListOf(StoreJson.TimeSlotJson("09:00", "20:00"))),
                                                       StoreJson.OpeningDayJson("tuesday", mutableListOf(StoreJson.TimeSlotJson("09:00", "20:00"))),
                                                       StoreJson.OpeningDayJson("wednesday", mutableListOf(StoreJson.TimeSlotJson("09:00", "20:00")))),
                                  isPrivate = false


        )

        val multipleSlotsPerDayStoreJson = StoreJson(pos = "50302",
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
                                                     openingDays = listOf(StoreJson.OpeningDayJson("monday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"), StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                          StoreJson.OpeningDayJson("tuesday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"), StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                          StoreJson.OpeningDayJson("wednesday", mutableListOf(StoreJson.TimeSlotJson("09:00", "20:00"))),
                                                                          StoreJson.OpeningDayJson("thursday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"), StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                          StoreJson.OpeningDayJson("friday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"), StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                          StoreJson.OpeningDayJson("saturday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"), StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                          StoreJson.OpeningDayJson("sunday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45")))),
                                                     isPrivate = false
        )

        val sameDayMultipleSlotEntriesStoreJson = StoreJson(pos = "50302",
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
                                                            openingDays = listOf(StoreJson.OpeningDayJson("monday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"))),
                                                                                 StoreJson.OpeningDayJson("monday", mutableListOf(StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                                 StoreJson.OpeningDayJson("tuesday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"))),
                                                                                 StoreJson.OpeningDayJson("tuesday", mutableListOf(StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                                 StoreJson.OpeningDayJson("wednesday", mutableListOf(StoreJson.TimeSlotJson("09:00", "20:00"))),
                                                                                 StoreJson.OpeningDayJson("thursday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"))),
                                                                                 StoreJson.OpeningDayJson("thursday", mutableListOf(StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                                 StoreJson.OpeningDayJson("friday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"))),
                                                                                 StoreJson.OpeningDayJson("friday", mutableListOf(StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                                 StoreJson.OpeningDayJson("saturday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45"))),
                                                                                 StoreJson.OpeningDayJson("saturday", mutableListOf(StoreJson.TimeSlotJson("14:00", "19:45"))),
                                                                                 StoreJson.OpeningDayJson("sunday", mutableListOf(StoreJson.TimeSlotJson("08:00", "12:45")))),
                                                            isPrivate = false
        )

        val storeDetailsJson = StoreDetailsJson(id = "id",
                                                tel = "tel",
                                                fax = "fax",
                                                email = "email",
                                                address1 = "address",
                                                address2 = "building",
                                                city = "city",
                                                zipCode = "zipcode",
                                                region = "region",
                                                lat = 0.0,
                                                long = 0.0,
                                                enseigne = "enseigne",
                                                vocation = "vocation",
                                                schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                          "12h00",
                                                                                          "14h00",
                                                                                          "19h45"),
                                                                  "mardi" to ScheduleJson("09h00",
                                                                                          "12h00",
                                                                                          "14h00",
                                                                                          "19h45"),
                                                                  "mercredi" to ScheduleJson("09h00",
                                                                                             "12h00",
                                                                                             "14h00",
                                                                                             "19h45")),
                                                services = listOf(StoreDetailsServiceJson("fid", "fidelite", "description")),
                                                activeDeliveryMethods = listOf("DRIVE", "A_DOMICILE")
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
                                                  townLabel = "Chateauponsac"),
                          services = listOf(Store.Service("bou", "Boucherie"),
                                            Store.Service("ess24", "Station service 24/24"),
                                            Store.Service("D", "Drive"),
                                            Store.Service("D24", "Drive 24")),
                          contact = Store.Contact(tel = "0555765758",
                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                  fax = "0555765900",
                                                  mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE), Store.ECommerceService(Store.AccessMode.DRIVE24)),
                          openingDays = listOf(OpeningDay(MONDAY, mutableListOf(Store.TimeSlot(LocalTime.parse("09:00"), LocalTime.parse("20:00")))),
                                               OpeningDay(TUESDAY, mutableListOf(Store.TimeSlot(LocalTime.parse("09:00"), LocalTime.parse("20:00")))),
                                               OpeningDay(WEDNESDAY, mutableListOf(Store.TimeSlot(LocalTime.parse("09:00"), LocalTime.parse("20:00")))))
        )
    }
}
