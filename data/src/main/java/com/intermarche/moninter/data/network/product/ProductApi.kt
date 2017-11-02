package com.intermarche.moninter.data.network.product

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductApi {

    @GET("rechercheproduits/v1/pdvs/{storeId}/products/byKeyword")
    fun search(@Path("storeId") posId: String,
               @Query("keyword") query: String,
               @Query("page") page: Int,
               @Query("size") size: Int?,
               @Query("sort") sort: Int?): Single<ProductsSearchResponse>
}