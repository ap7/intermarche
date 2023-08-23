package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson.ProspectusJson
import com.intermarche.moninter.data.network.store.prospectus.ProspectusSummaryResponseJson.ProspectusSummaryJson
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProspectusITMApi {
    @GET("prospectus/v1/stores/{storeId}/prospectus")
    suspend fun getProspectusesByStoreId(@Path("storeId") storeId: String): List<ProspectusSummaryJson>

    @GET("prospectus/v1/prospectus")
    suspend fun getProspectusesIpaper(): ProspectusIpaperListJson

    @GET("prospectus/v1/stores/{storeId}/prospectus/{prospectusCode}")
    fun getProspectus(
        @Path("prospectusCode") prospectusCode: Long,
        @Path("storeId") storeId: String,
    ): Single<ProspectusJson>

    @GET("prospectus/v1/stores/{storeId}/prospectus/{prospectusCode}/products")
    fun getProspectusProducts(
        @Path("prospectusCode") prospectusCode: Long,
        @Path("storeId") storeId: String,
        @Query("query") searchTerm: String?,
        @Query("brand") brands: String?,
        @Query("universe") universes: String?,
    ): Single<ProspectusProductListResponseJson>
}
