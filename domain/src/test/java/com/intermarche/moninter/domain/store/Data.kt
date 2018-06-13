package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot

object Data {
    val store = Store(
            id = "storeId",
            tradeNameLabel = "tradeNameLabel",
            modelLabel = "modelLabel",
            contact = null,
            address = Store.Address(address = "address",
                                    latLon = LatLon(0.0, 0.0),
                                    townLabel = "townLabel",
                                    postCode = "12345"),
            services = emptyList(),
            eCommerceServices = emptyList(),
            openingDays = emptyList(),
            distance = null
    )
}