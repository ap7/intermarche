package com.intermarche.moninter.data.network.store

import io.reactivex.Single
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StoreApi {

    @GET("pdvs/api/v1/pdvs/latitudeNW/{latNW}/longitudeNW/{lonNW}/latitudeSE/{latSE}/longitudeSE/{lonSE}/nbMinimumResultat/{nbMinResults}")
    fun search(@Path("latNW") latNW: Double,
               @Path("lonNW") lonNW: Double,
               @Path("latSE") latSE: Double,
               @Path("lonSE") lonSE: Double,
               @Path("nbMinResults") minResult: Int,
               @Query("locationLat") lat: Double,
               @Query("locationLong") long: Double): Single<Response<StoresSearchResponse>>

    @GET("pdvs/v1/pdvs/{idStore}")
    fun storeDetails(@Path("idStore") id: String): Single<StoreDetailsJson>
}