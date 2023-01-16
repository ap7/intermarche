package com.intermarche.moninter.domain.store

val storeFixtureLegacy = Store(
    id = "storeId",
    storeCode = "07655",
    tradeNameLabel = "tradeNameLabel",
    modelLabel = "modelLabel",
    contact = null,
    address = Store.Address(
        address = "address",
        latLon = LatLon(0.0, 0.0),
        townLabel = "townLabel",
        postCode = "12345"
    ),
    services = emptyList(),
    eCommerceServices = emptyList(),
    openingDays = emptyList(),
    distance = null,
    exceptionalDates = emptyList()
)
