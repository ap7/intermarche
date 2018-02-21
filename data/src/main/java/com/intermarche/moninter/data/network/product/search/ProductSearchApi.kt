package com.intermarche.moninter.data.network.product.search

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface ProductSearchApi {

    @POST("rechercheproduits/v3/pdvs/{storeId}/products/byKeywordAndCategory")
    fun search(@Path("storeId") posId: String,
               @Body body: ProductSearchRequestJson): Single<ProductsSearchResponseJson>
}