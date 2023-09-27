package com.intermarche.moninter.data.product.endcap

import com.intermarche.moninter.data.network.product.search.EndCapProductJson
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface EndCapApi {
    @POST("produits/v1/stores/{storeId}/products/endcap")
    fun fetchEndCapProducts(
        @Path("storeId") storeId: String,
        @Body body: EndCapRequestJson,
    ): Single<List<EndCapProductJson>>
}
