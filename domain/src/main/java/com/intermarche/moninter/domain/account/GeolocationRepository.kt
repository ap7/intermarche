package com.intermarche.moninter.domain.account

interface GeolocationRepository {

    suspend fun addressAutoComplete(addressLine: String, country: Account.Country): Result<List<AddressAutoComplete>>

    suspend fun addressSupplements(address: AddressAutoComplete): Result<List<String>>
}

data class AddressAutoComplete(
    val label: String,
    val postalCode: String,
    val city: String,
    val streetNumber: String,
    val streetName: String,
    val country: String,
    val streetId: String,
    val longitude: Double?,
    val latitude: Double?,
    val checksum: String,
) {
    val line3 get() = "$streetNumber $streetName"
    fun asTwoLines() = "$streetNumber $streetName\n$postalCode $city"
}
