package com.intermarche.moninter.data.mkpSellerpInfo

import com.intermarche.moninter.data.mkpSellerpInfo.data.MkpSellerEvaluationRootJson
import com.intermarche.moninter.data.mkpSellerpInfo.data.MkpSellerInfoContainerJson
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MkpSellerInfoApi {
    @GET("produits/v1/seller/{selleId}")
    suspend fun getSellerInformation(@Path("selleId") shopId: String): MkpSellerInfoContainerJson

    @GET("produits/v1/seller/{selleId}/evaluations")
    suspend fun getMkpSellerEvaluation(
        @Path("selleId") sellerId: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): MkpSellerEvaluationRootJson
}
