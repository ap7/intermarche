package com.intermarche.moninter.data.network.games

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface GamesApi {

    @POST("games/v1/customers/{customerId}/games")
    suspend fun getSessions(
        @Path("customerId") userId: String,
        @Body requestJson: GamesSessionRequestJson
    ): Response<GameSessionsJson>

    @POST("games/v1/customers/{customerId}/play")
    suspend fun playSession(
        @Path("customerId") userId: String,
        @Body requestJson: GamesSessionPlayRequestJson
    ): Response<GameSessionPlayResponseJson>

    @GET("/animations-commerciales/v1/gamesCampaign")
    suspend fun getCampaign(): Response<GameCampaignResponseJson>
}
