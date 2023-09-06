package com.intermarche.moninter.ui.store

import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.localZone
import org.threeten.bp.Instant
import org.threeten.bp.ZonedDateTime

class Data {

    val domain by lazy { Data.Domain() }

    class Domain {

        val store = Store(
            id = "storeId",
            storeCode = "storeCode",
            tradeNameLabel = "tradeNameLabel",
            modelLabel = "modelLabel",
            contact = Store.Contact("tel", "mail", "fax", "mobile"),
            address = Store.Address(
                "address",
                null,
                LatLon(0.0, 0.0),
                "postCode",
                "townLabel",
                "region",
            ),
            services = listOf(Store.Service("serviceCode", "serviceName")),
            eCommerceServices = listOf(
                Store.ECommerceService(Store.AccessMode.DRIVE),
                Store.ECommerceService(Store.AccessMode.DRIVE24),
            ),
            openingDays = emptyList(),
            distance = 1,
            geoIdentity = null,
            exceptionalDates = null,
        )
    }

    private val cal = ZonedDateTime.of(
        2020,
        9,
        5,
        0,
        0,
        0,
        0,
        localZone,
    )

    private val instant = Instant.from(
        cal,
    )

    val gasPrices = GasPricesForStation(
        instant,
        listOf(
            GasPrice(
                type = E10,
                name = "E10",
                price = 1.275,
                updateDate = instant,
            ),
            GasPrice(
                type = SP98,
                name = "SP98",
                price = 1.349,
                updateDate = instant,
            ),
            GasPrice(
                type = SP95,
                name = "SP95",
                price = 1.329,
                updateDate = instant,
            ),
            GasPrice(
                type = GAZOLE,
                name = "Gazole",
                price = 1.179,
                updateDate = instant,
            ),
        ),
    )
}
