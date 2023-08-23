package com.intermarche.moninter.data.network.account.util

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface GeolocationApi {

    @GET("geolocalisation/v1/addresses/supplements")
    suspend fun getAddressesSupplements(
        @Query("streetNumber") streetNumber: String?,
        @Query("streetId") streetId: String,
        @Query("country") countryCode: String,
        @Query("scope") scope: String,
    ): AddressSupplementJson

    @POST("geolocalisation/v1/addresses/supplements")
    suspend fun getAddressesSupplements(
        @Query("country") countryCode: String,
        @Query("scope") scope: String,
        @Body address: AddressJson,
    ): AddressSupplementJson

    @GET("geolocalisation/v1/addresses/autocomplete")
    suspend fun getAddressesAutocomplete(
        @Query("input") search: String,
        @Query("country") countryCode: String,
    ): List<AddressJson>

    @GET("geolocalisation/v1/addresses/search")
    suspend fun searchAddresses(
        @Query("input") search: String,
        @Query("country") countryCode: String,
    ): List<AddressJson>

    @GET("geolocalisation/v1/communes")
    fun getCities(@Query("code_postal") zipcode: String): Single<List<CityJson>>
}
