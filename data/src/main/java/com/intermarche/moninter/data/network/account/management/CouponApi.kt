package com.intermarche.moninter.data.network.account.management

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface CouponApi {

    @GET("bonachat/v1/consommateurs/{consumerId}/bons-achat")
    fun getCoupons(@Path("consumerId") consumerId: String): Single<List<StoreCouponsJson>>
}
