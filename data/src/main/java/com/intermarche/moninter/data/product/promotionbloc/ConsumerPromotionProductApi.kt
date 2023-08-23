package com.intermarche.moninter.data.product.promotionbloc

import com.intermarche.moninter.data.network.product.ProductJson
import retrofit2.http.GET
import retrofit2.http.Path

interface ConsumerPromotionProductApi {
    @GET("produits/v2/consommateurs/{customerId}/promotional-products")
    suspend fun fetchConsumerPromotionProduct(
        @Path("customerId") customerId: String,
    ): List<ProductJson>
}
