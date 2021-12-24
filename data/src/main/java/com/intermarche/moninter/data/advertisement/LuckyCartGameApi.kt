package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.advertisement.LuckyCartGameResponse
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface LuckyCartGameApi {

    @GET("game/cust/{USER_ID}/mobile")
    fun getGameAd(@Path("USER_ID") userId: String): Single<LuckyCartGameResponse>
}
