package com.intermarche.moninter.domain.account.address

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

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
    val supplements: List<String> = emptyList(),
    val isFreeEntry: Boolean = false,
) : Parcelable {
    val line3 get() = if (streetNumber.isNotBlank()) "$streetNumber $streetName" else streetName
    fun asTwoLines() = "$line3\n$postalCode $city"
    fun asOneLine() = "$line3 $postalCode $city"
    fun hasManyStreetNumbers() = streetNumberList.size > 1
}

@Keep
data class AddressSupplement(
    val longitude: Double?,
    val latitude: Double?,
    val supplements: List<String>,
    val checksum: String,
)

@Keep
enum class SupplementScope {
    STORE_LOCATOR, ACCOUNT
}
