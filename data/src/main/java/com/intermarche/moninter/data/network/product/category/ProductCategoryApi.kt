package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.network.cart.Catalogue
import io.reactivex.Single
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductCategoryApi {

    @GET("arborescence-produit/v1/pdvs/{pdvId}/categories")
    fun categories(
        @Header("If-None-Match") lastHash: String?,
        @Path("pdvId") storeId: String,
        @Query("catalog") catalogue: List<String> = listOf(Catalogue.MKP.value, Catalogue.PDV.value)
    ): Single<Response<ProductCategoryResponseJson>>
}
