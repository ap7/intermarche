package com.intermarche.moninter.data.advertisement.luckycartevents

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface LuckyCartShopperEventsApi {

    @POST("/v1/event")
    suspend fun sendCart(
        @Body body: LuckyCartEventJson,
    ): Response<Unit>
}
