package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.advertisement.LuckyCartGameResponse
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface LuckyCartGameApi {

    @GET("game/{CART_UID}/mobile")
    fun getGameAd(@Path("CART_UID") commandId: String): Single<LuckyCartGameResponse>
}