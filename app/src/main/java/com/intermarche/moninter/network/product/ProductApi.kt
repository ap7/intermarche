package com.intermarche.moninter.network.product

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductApi {

    @GET("/api/v1/products")
    fun search(@Query("pdv") posId: String,
               @Query("keyword") query: String,
               @Query("page") page: Int,
               @Query("size") size: Int?,
               @Query("sort") sort: Int?): Single<ProductsSearchResponse>
}