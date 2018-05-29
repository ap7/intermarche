package com.intermarche.moninter.data.network.account.util

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Query

interface GeolocationApi {

    @GET("/geolocalisation/v1/communes")
    fun getCities(@Query("code_postal") zipcode: String): Single<List<CityJson>>

}