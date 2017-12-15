package com.intermarche.moninter.data.network.product.search

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductSearchApi {

    @POST("rechercheproduits/v1/pdvs/{storeId}/products/byKeywordAndCategory")
    fun search(@Path("storeId") posId: String,
               @Query("keyword") query: String?,
               @Query("categoryId") categoryId: Int?,
               @Query("page") pageIndex: Int,
               @Query("size") pageSize: Int,
               @Body body: ProductSearchRequest): Single<ProductsSearchResponse>
}