package com.intermarche.moninter.data.sellerpage

import com.intermarche.moninter.data.sellerpage.data.MkpSellerInfoContainerJson
import retrofit2.http.GET
import retrofit2.http.Path

interface MkpSellerInfoApi {
    @GET("produits/v1/seller/{selleId}")
    suspend fun getSellerInformation(@Path("selleId") shopId: String):
        MkpSellerInfoContainerJson
}
