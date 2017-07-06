package com.intermarche.moninter.network.product

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductApi {

    @GET("produits/recherche/v0/recherche")
    fun search(@Query("pdv") posId: String, @Query("recherche") query: String): Single<ProductsSearchResponse>
}