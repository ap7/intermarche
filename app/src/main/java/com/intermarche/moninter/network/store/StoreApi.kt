package com.intermarche.moninter.network.store

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Query

interface StoreApi {

    @GET("pdv/recherche")
    fun search(@Query("latitude") lat: Double,
               @Query("longitude") long: Double,
               @Query("nbResultats") minResult: Int,
               @Query("zone") zone: String): Single<StoresSearchResponse>
}
