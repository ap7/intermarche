package com.intermarche.moninter.data.network.games

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GamesApi {

    @GET("animations-commerciales/v1/customers/{customerId}/game-sessions")
    suspend fun getSessions(
        @Path("customerId") userId: String,
        @Query("type") type: String,
        @Query("code") code: String?,
    ): Response<GameSessionsJson>

    @GET("animations-commerciales/v1/customers/{customerId}/games/sessions/{sessionId}/play")
    suspend fun playSession(
        @Path("customerId") userId: String,
        @Path("sessionId") sessionId: String,
    ): Response<GameSessionPlayResponseJson>

    @GET("/animations-commerciales/v1/game-campaigns")
    suspend fun getCampaign(): Response<GameCampaignResponseJson>
}
