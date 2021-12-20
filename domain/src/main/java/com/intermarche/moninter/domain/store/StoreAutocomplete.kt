package com.intermarche.moninter.domain.store

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class StoreAutocomplete(
    val storeId: String,
    val modelLabel: String?,
    val tradeNameLabel: String,
    val address: AddressAutocomplete
) : Parcelable {

    @Parcelize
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
        val sourceGPS: String
    ) : Parcelable

}

