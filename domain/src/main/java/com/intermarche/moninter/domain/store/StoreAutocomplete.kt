package com.intermarche.moninter.domain.store

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class StoreAutocomplete(
    val storeId: String,
    val modelLabel: String?,
    val tradeNameLabel: String,
    val address: AddressAutocomplete,
) : Parcelable {

    @Parcelize
    @Keep
    data class AddressAutocomplete(
        val catchmentArea: String?,
        val address: String,
        val additionalAddress: String?,
        val postCode: String,
        val longitude: String,
        val latitude: String,
        val townLabel: String,
        val typeAddress: Int,
        val source: String,
        val score: Double,
        val sourceGPS: String,
    ) : Parcelable
}
