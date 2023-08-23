package com.intermarche.moninter.domain.gasstation

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.Store
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class GasStationDetails(
    val id: String,
    val address: GasStationDetailAddress?,
    val openingDays: List<Store.OpeningDay>,
    val exceptionalDates: List<Store.ExceptionalDate>?,
    val services: List<GasStationDetailService>,
) : Parcelable

@Parcelize
@Keep
data class GasStationDetailAddress(
    val additionalAddress: String?,
    val address: String?,
    val zipCode: String?,
    val city: String?,
    val latitude: Double?,
    val longitude: Double?,
) : Parcelable

@Parcelize
@Keep
data class GasStationDetailService(
    val label: String?,
    val pictoUrl: String?,
) : Parcelable
