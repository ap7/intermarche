package com.intermarche.moninter.data.network.gasstation

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.store.StoreJson
import com.intermarche.moninter.data.network.store.toExceptionalDates
import com.intermarche.moninter.data.network.store.toOpeningDays
import com.intermarche.moninter.domain.gasstation.GasStationDetails

@Keep
data class GasStationDetailJson(
    @SerializedName("storeId") val storeId: String?,
    @SerializedName("openingHours") val openings: List<StoreJson.OpeningJson>?,
    @SerializedName("exceptionDates") val exceptionalDates: List<StoreJson.ExceptionalDateJson>?
)

internal fun GasStationDetailJson.toDomain(): GasStationDetails {
    val calendar = StoreJson.CalendarJson(openings, exceptionalDates)
    return GasStationDetails(
        storeId ?: "",
        calendar.toOpeningDays(),
        calendar.toExceptionalDates(),
    )
}
