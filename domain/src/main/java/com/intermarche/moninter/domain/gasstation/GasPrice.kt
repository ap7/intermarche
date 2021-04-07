package com.intermarche.moninter.domain.gasstation

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import java.util.Date

@Parcelize
data class GasPrice(
        val type: Type,
        val name: String,
        val price: Double,
        val updateDate: Date
): Parcelable {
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
