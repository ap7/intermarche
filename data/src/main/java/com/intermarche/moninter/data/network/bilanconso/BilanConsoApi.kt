package com.intermarche.moninter.data.network.bilanconso

import com.intermarche.moninter.data.network.product.ProductJson
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BilanConsoApi {

    @GET("consommateur/v1/customers/{accountId}/savings")
    fun getSavings(
        @Path("accountId") accountId: String,
        @Query("previousMonths") previousMonths: Int?,
        @Query("year") year: Int?,
    ): Single<BilanConsoSavingsJson>

    @GET("consommateur/v1/customers/{accountId}/reports")
    fun getReports(
        @Path("accountId") accountId: String,
        @Query("previousMonths") previousMonths: Int?,
        @Query("year") year: Int?,
    ): Single<BilanConsoReportsJson>

    @GET("consommateur/v1/products/customers/{accountId}/alternatives_products")
    fun getProductsByScore(
        @Path("accountId") accountId: String,
        @Query("category") scoreKey: String,
        @Query("previousMonths") previousMonths: Int?,
        @Query("year") year: Int?,
        @Query("storeId") pdvId: String,
    ): Single<List<ProductJson>>
}
