package com.intermarche.moninter.data.network.account.orders

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface TicketsApi {

    @POST("commandes/v1/customers/{customerId}/transactions")
    suspend fun getTickets(
        @Path("customerId") userId: String,
        @Body requestJson: TicketsRequestJson
    ): Response<TicketsResponseJson>
}
