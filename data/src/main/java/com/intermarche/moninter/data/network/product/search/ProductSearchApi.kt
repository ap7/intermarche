package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.product.ProductJson
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ProductSearchApi {

    @POST("produits/v2/pdvs/{storeId}/products/byKeywordAndCategory")
    fun search(@Path("storeId") posId: String,
               @Body body: ProductSearchRequestJson): Single<ProductsSearchResponseJson>

    @GET("produits/v2/consommateurs/{idAccount}/pdvs/{pdvId}/produits-favoris")
    fun usualProducts(@Path("idAccount") accountId: String,
                      @Path("pdvId") storeId: String): Single<List<ProductJson>>
}