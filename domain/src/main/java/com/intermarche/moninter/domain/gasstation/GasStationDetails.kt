package com.intermarche.moninter.domain.gasstation

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.Store
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class GasStationDetails(
    val id: String,
    val openingDays: List<Store.OpeningDay>,
    val exceptionalDates: List<Store.ExceptionalDate>?
) : Parcelable
