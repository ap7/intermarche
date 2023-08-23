package com.intermarche.moninter.data.network.gasstation

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import org.threeten.bp.Instant
import java.util.Date

@Keep
data class GasStationPricesJson(
    @SerializedName("storeId") val storeId: String?,
    @SerializedName("lastPriceUpdateDate") val lastPriceUpdate: Date?,
    @SerializedName("gasPrices") val gasPrices: List<GasPriceJson>?,
) {
    @Keep
    data class GasPriceJson(
        @SerializedName("gasId") val gasId: Int,
        @SerializedName("gasName") val gasName: String,
        @SerializedName("updateDate") val updateDate: Date,
        @SerializedName("price") val price: Double,
        @SerializedName("fuelDisplayPosition") val fuelDisplayPosition: Int,
    )

    fun toDomain(): GasPricesForStation {
        return GasPricesForStation(
            lastPriceUpdate?.let { Instant.ofEpochMilli(it.time) },
            gasPrices?.sortedBy { it.fuelDisplayPosition }?.map {
                GasPrice(
                    type = gasNameToType(it.gasId),
                    name = it.gasName,
                    price = it.price,
                    updateDate = Instant.ofEpochMilli(it.updateDate.time),
                )
            },
        )
    }

    private fun gasNameToType(gasId: Int): GasPrice.Type {
        return when (gasId) {
            1 -> GasPrice.Type.E10
            6 -> GasPrice.Type.SP98
            5 -> GasPrice.Type.SP95
            2 -> GasPrice.Type.E85
            3 -> GasPrice.Type.GAZOLE
            4 -> GasPrice.Type.GPL
            else -> GasPrice.Type.UNKNOWN
        }
    }
}
