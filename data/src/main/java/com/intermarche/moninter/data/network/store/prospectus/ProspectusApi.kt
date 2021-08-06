package com.intermarche.moninter.data.network.store.prospectus

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

//CACOM
//TODO : Change URL
interface ProspectusApi {

    @GET("services/1ecfe476d4d17baf30175f1d0647b3e3ec824672/catalog_shop/{storeId}")
    fun getProspectuses(@Path("storeId") storeId: String): Single<retrofit2.Response<HomeProspectusResponseJson>>

    @GET("services/1ecfe476d4d17baf30175f1d0647b3e3ec824690/catalog/{prospectusId}")
    fun getProspectus(@Path("prospectusId") prospectusId: Int): Single<ProspectusResponseJson>

    @GET("services/1ecfe476d4d17baf30175f1d0647b3e3ec824690/catalog/{prospectusId}/list/search")
    fun getCatalog(@Path("prospectusId") prospectusId: Int,
                   @Query("query") searchTerm: String?,
                   @Query("mark") brands: String?,
                   @Query("univers") universes: String?): Single<ProspectusProductListResponseJson>
}
