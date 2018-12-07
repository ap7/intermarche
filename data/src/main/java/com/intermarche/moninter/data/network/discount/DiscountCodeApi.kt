package com.intermarche.moninter.data.network.discount

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DiscountCodeApi {

    @GET("codereduction/v1/consommateurs/{accountId}/code-reductions/{discountCode}")
    fun validateDiscountCode(@Path("accountId") accountId: String,
                             @Path("discountCode") discountCode: String,
                             @Query("typeLivraison") deliveryType: String?): Single<DiscountCodeResponse>

    @GET("codereduction/v1/consommateurs/{accountId}/code-reductions")
    fun getDiscountCodes(@Path("accountId") accountId: String): Single<List<DiscountCodeResponse>>
}