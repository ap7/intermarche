package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.store.delivery.NextTimeSlotJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface StoreApi {

    @GET("pdvs/v4/pdvs/zone")
    suspend fun findPdvs(
        @Query("nw_lat") latNW: Double?,
        @Query("nw_lon") lonNW: Double?,
        @Query("se_lat") latSE: Double?,
        @Query("se_lon") lonSE: Double?,
        @Query("min") minResult: Int?,
        @Query("lat") lat: Double?,
        @Query("lon") long: Double?,
        @Query("r") radius: Int?
    ): StoresSearchResponseJson

    @GET("pdvs/v4/pdvs/zone")
    fun search(
        @Query("nw_lat") latNW: Double?,
        @Query("nw_lon") lonNW: Double?,
        @Query("se_lat") latSE: Double?,
        @Query("se_lon") lonSE: Double?,
        @Query("min") minResult: Int?,
        @Query("lat") lat: Double?,
        @Query("lon") long: Double?,
        @Query("r") radius: Int?
    ): Single<Response<StoresSearchResponseJson>>

    @GET("pdvs/v3/pdvs/{idStore}")
    fun storeDetails(@Path("idStore") id: String): Single<StoreJson>

    @GET("creneaux/v1/pdvs/{storeId}/creneaux")
    fun storeTimeSlots(
        @Path("storeId") id: String,
        @Query("externalLad") lad: Boolean? = if (FeatureFlippingConfig.isLadEnabled()) true else null
    ): Single<StoreDeliveryJson>

    @GET("creneaux/v1/pdvs/{storeId}/prochains-creneaux")
    suspend fun storeNextTimeSlots(@Path("storeId") id: String): List<NextTimeSlotJson>

    @GET("pdvs/v3/pdvs/search-by-commune")
    suspend fun getStoresShippingForCity(
        @Query("commune") city: String,
        @Query("code_postal") zipCode: String
    ): List<SigmaStoreDetailJson>

    @GET("pdvs/v3/pdvs/search-by-commune")
    fun getStoresShippingInCity(
        @Query("commune") city: String,
        @Query("code_postal") zipCode: String
    ): Single<List<SigmaStoreDetailJson>>

    @POST("pdvs/v3/pdvs/{storeId}/adresses-livraison")
    suspend fun getCitiesShippedByStore(
        @Path("storeId") storeId: String,
        @Body request: GetCitiesShippedByStoreRequestJson
    ): List<ShippedCityJson>

    @GET("pdvs/v2/pdvs/{idStore}/verification-code/{accessCode}")
    fun checkPassword(
        @Path("idStore") storeId: String,
        @Path("accessCode") accessCode: String
    ): Completable
}
