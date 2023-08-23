package com.intermarche.moninter.domain.gasstation

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize
import org.threeten.bp.Instant

@Parcelize
@Keep
data class GasPricesForStation(
    val lastPriceUpdate: Instant?,
    var gasPrices: List<GasPrice>?,
) : Parcelable

@Parcelize
@Keep
data class GasPrice(
    val type: Type,
    val name: String,
    val price: Double,
    val updateDate: Instant,
) : Parcelable {
    enum class Type {
        E10,
        SP98,
        SP95,
        E85,
        GAZOLE,
        GPL,
        UNKNOWN,
    }
}
