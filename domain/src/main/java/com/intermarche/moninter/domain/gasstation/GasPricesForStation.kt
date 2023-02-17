package com.intermarche.moninter.domain.gasstation

import android.os.Parcelable
import androidx.annotation.Keep
import java.util.Date
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class GasPricesForStation(
    val lastPriceUpdate: Date?,
    var gasPrices: List<GasPrice>?
) : Parcelable

@Parcelize
@Keep
data class GasPrice(
    val type: Type,
    val name: String,
    val price: Double,
    val updateDate: Date
) : Parcelable {
    enum class Type {
        E10,
        SP98,
        SP95,
        E85,
        GAZOLE,
        GPL,
        UNKNOWN
    }
}
