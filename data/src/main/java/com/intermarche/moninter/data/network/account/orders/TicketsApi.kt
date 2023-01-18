package com.intermarche.moninter.data.network.account.orders

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface TicketsApi {

    @GET("/tickets/v1/{userId}/listTickets")
    suspend fun getTickets(
        @Path("userId") userId: String
    ): Response<TicketsResponseJson>
}
