package com.intermarche.moninter.ui.store

import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.Instant
import java.util.Calendar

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

    private val cal = Calendar.getInstance()

    init {
        cal.set(Calendar.YEAR, 2020)
        cal.set(Calendar.MONTH, 8)
        cal.set(Calendar.DAY_OF_MONTH, 5)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }

    private val instant = Instant.ofEpochMilli(cal.time.time)

    val gasPricesUpdateDate = cal.time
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
