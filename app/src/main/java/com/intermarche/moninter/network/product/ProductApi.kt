package com.intermarche.moninter.network.product

import retrofit2.http.GET

interface ProductApi {

    @GET("produits/recherche/v2/recherche")
    fun search(@retrofit2.http.Query("pdv") posId: Int, @retrofit2.http.Query("recherche") query: String): io.reactivex.Single<ProductsSearchResponse>
}