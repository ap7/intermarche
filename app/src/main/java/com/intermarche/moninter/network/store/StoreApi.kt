package com.intermarche.moninter.network.store

import io.reactivex.Single
import retrofit2.http.POST
import retrofit2.http.Query

interface StoreApi {

    @POST("pdv/recherche")
    fun search(@Query("latitude") lat: Double,
               @Query("longitude") long: Double,
               @Query("nbResultats") resultsNbr: Int,
               @Query("zone") zone: String): Single<StoresSearchResponse>
}
