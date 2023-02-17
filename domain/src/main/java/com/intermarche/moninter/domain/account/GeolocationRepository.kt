package com.intermarche.moninter.domain.account

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress
import kotlinx.parcelize.Parcelize

interface GeolocationRepository {

    suspend fun addressAutoComplete(
        addressLine: String,
        country: Account.Country
    ): Result<List<AddressAutoComplete>>

    suspend fun searchAddress(
        addressLine: String,
        countryCode: String
    ): Result<List<StoreAutoCompleteAddress>>

    suspend fun addressSupplements(
        address: AddressAutoComplete,
        scope: SupplementScope
    ): Result<List<String>>

    suspend fun getLocationForAddress(
        address: StoreAutoCompleteAddress,
        scope: SupplementScope
    ): Result<StoreAutoCompleteAddress>
}

@Keep
@Parcelize
data class AddressAutoComplete(
    val postalCode: String = "",
    val city: String = "",
    val streetNumber: String = "",
    val streetName: String = "",
    val country: String = "",
    val streetId: String = "",
    val longitude: Double? = null,
    val latitude: Double? = null,
    val checksum: String = "",
    val locality: String? = null,
    val streetNumberList: List<String> = emptyList(),
    val isFreeEntry: Boolean = false
) : Parcelable {
    val line3 get() = if (streetNumber.isNotBlank()) "$streetNumber $streetName" else streetName
    fun asTwoLines() = "$line3\n$postalCode $city"
    fun asOneLine() = "$line3 $postalCode $city"

    fun hasManyStreetNumbers() = streetNumberList.size > 1
}

@Keep
enum class SupplementScope {
    STORE_LOCATOR, ACCOUNT
}
