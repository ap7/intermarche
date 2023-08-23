package com.intermarche.moninter.data.network.gasstation

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.store.StoreJson
import com.intermarche.moninter.data.network.store.toExceptionalDates
import com.intermarche.moninter.data.network.store.toOpeningDays
import com.intermarche.moninter.domain.gasstation.GasStationDetailAddress
import com.intermarche.moninter.domain.gasstation.GasStationDetailService
import com.intermarche.moninter.domain.gasstation.GasStationDetails

@Keep
data class GasStationDetailJson(
    @SerializedName("storeId") val storeId: String?,
    @SerializedName("address") val address: GasStationDetailAddressJson?,
    @SerializedName("services") val services: List<GasStationDetailServicesJson>?,
    @SerializedName("openingHours") val openings: List<StoreJson.OpeningJson>?,
    @SerializedName("exceptionDates") val exceptionalDates: List<StoreJson.ExceptionalDateJson>?,
)

@Keep
data class GasStationDetailAddressJson(
    @SerializedName("additionalAddress") val additionalAddress: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("zipCode") val zipCode: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
)

@Keep
data class GasStationDetailServicesJson(
    @SerializedName("label") val label: String?,
    @SerializedName("pictoUrl") val pictoUrl: String?,
)

internal fun GasStationDetailJson.toDomain(): GasStationDetails {
    val calendar = StoreJson.CalendarJson(openings, exceptionalDates)
    return GasStationDetails(
        storeId ?: "",
        address?.let {
            GasStationDetailAddress(
                it.additionalAddress,
                it.address,
                it.zipCode,
                it.city,
                it.latitude,
                it.longitude,
            )
        },
        calendar.toOpeningDays(),
        calendar.toExceptionalDates(),
        services = services?.mapNotNull { it.toDomain() } ?: emptyList(),
    )
}

internal fun GasStationDetailServicesJson.toDomain(): GasStationDetailService? {
    return if (label != null && pictoUrl != null) {
        GasStationDetailService(label, pictoUrl)
    } else {
        null
    }
}
