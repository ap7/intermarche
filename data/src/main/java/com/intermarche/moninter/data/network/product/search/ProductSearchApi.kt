package com.intermarche.moninter.data.network.product.search

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductSearchApi {

    @POST("rechercheproduits/v2/pdvs/{storeId}/products/byKeywordAndCategory")
    fun search(@Path("storeId") posId: String,
               @Body body: ProductSearchRequest): Single<ProductsSearchResponse>
}