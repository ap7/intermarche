package com.intermarche.moninter.data

import com.google.common.truth.Truth
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.data.store.Store.AccessMode
import com.intermarche.moninter.data.store.Store.Contact
import com.intermarche.moninter.data.store.Store.ECommerceService
import com.intermarche.moninter.data.store.Store.Service
import com.intermarche.moninter.data.store.Store.TimeSlot
import com.intermarche.moninter.utils.Clock
import org.junit.Test

class StoreTest {

    @Test
    fun should_compute_open_till() {

        val store = Store(pos = "50302",
                          tradeNameLabel = "INTERMARCHE",
                          modelLabel = "CONTACT",
                          address = Store.Address(address = "AVENUE DE LORRAINE",
                                                  additionalAddress = "LE REPEROUX",
                                                  postCode = "87290",
                                                  latLon = LatLon(46.13396, 1.27541),
                                                  townLabel = "CHATEAUPONSAC"),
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
                          openingDays = linkedMapOf(Pair("lundi", mutableListOf(TimeSlot("09:00", "20:00"))),
                                                    Pair("mardi", mutableListOf(TimeSlot("09:00", "20:00"))),
                                                    Pair("mercredi", mutableListOf(TimeSlot("09:00", "20:00")))),
                          openTill = null

        )

        Truth.assertThat(store.computeOpenTill(clock = object : Clock {
            override fun getCurrentTime() = 1503396662173
        })).isEqualTo(1503424800000)

    }
}
