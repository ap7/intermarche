package com.intermarche.moninter.ui.store

import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store

class Data {

    val domain by lazy { Data.Domain() }

    class Domain {

        val store = Store(id = "storeId",
                          tradeNameLabel = "tradeNameLabel",
                          modelLabel = "modelLabel",
                          contact = Store.Contact("tel", "mail", "fax", "mobile"),
                          address = Store.Address("address", null,
                                                  LatLon(0.0, 0.0),
                                                  "postCode",
                                                  "townLabel",
                                                  "region"),
                          services = listOf(Store.Service("serviceCode", "serviceName")),
                          eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE), Store.ECommerceService(Store.AccessMode.DRIVE24)),
                          openingDays = emptyList(),
                          distance = 1,
                          geoIdentity = null,
                          exceptionalDates = null)
    }

}

