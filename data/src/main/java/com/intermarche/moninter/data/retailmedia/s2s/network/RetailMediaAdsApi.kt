package com.intermarche.moninter.data.retailmedia.s2s.network

import com.intermarche.moninter.data.retailmedia.s2s.network.model.SearchAdsRequestJson
import com.intermarche.moninter.data.retailmedia.s2s.network.model.SearchAdsResponseJson
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface RetailMediaAdsApi {

    @POST("produits/v1/stores/{storeCode}/ads")
    suspend fun fetchRetailMediaAds(
        @Path("storeCode") storeId: String,
        @Body body: SearchAdsRequestJson,
    ): SearchAdsResponseJson
}
