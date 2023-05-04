package com.intermarche.moninter.data.network.games

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GamesApi {

    @POST("animations-commerciales/v1/customers/{customerId}/games/sessions")
    suspend fun getSessions(
        @Path("customerId") userId: String,
        @Query("type") type: String,
        @Query("code") code: String,
    ): Response<GameSessionsJson>

    @POST("animations-commerciales/v1/customers/{customerId}/sessions/{sessionId}/play")
    suspend fun playSession(
        @Path("customerId") userId: String,
        @Path("sessionId") sessionId: String,
    ): Response<GameSessionPlayResponseJson>

    @GET("/animations-commerciales/v1/gamesCampaign")
    suspend fun getCampaign(): Response<GameCampaignResponseJson>
}
