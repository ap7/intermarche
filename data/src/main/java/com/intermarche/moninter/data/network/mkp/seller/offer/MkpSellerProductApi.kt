package com.intermarche.moninter.data.network.mkp.seller.offer

import com.intermarche.moninter.data.network.mkp.seller.offer.data.SellerOffersRequestJson
import com.intermarche.moninter.data.network.product.search.ProductsSearchResponseJson
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface MkpSellerProductApi {

    @POST("produits/v1/{storeId}/seller/{shopId}/offers")
    fun fetchSellerOffers(
        @Path("storeId") storeId: String,
        @Path("shopId") shopId: String,
        @Body body: SellerOffersRequestJson,
    ): Single<ProductsSearchResponseJson>
}
