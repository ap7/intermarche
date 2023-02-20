package com.intermarche.moninter.data.network.account.orders

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming

interface TicketsApi {

    @POST("consommateur/v1/customers/{customerId}/transactions")
    suspend fun getTickets(
        @Path("customerId") userId: String,
        @Body requestJson: TicketsRequestJson
    ): Response<TicketsResponseJson>

    @GET("consommateur/v1/customers/{customerId}/receipts/{transactionId}/transactions")
    suspend fun getTicketDetails(
        @Path("customerId") userId: String,
        @Path("transactionId") transactionId: String
    ): Response<TicketDetailResponseJson>

    @Headers("accept:application/pdf")
    @Streaming
    @GET("consommateur/v1/customers/{customerId}/downloads/{receiptId}/transactions")
    suspend fun getReceiptUrl(
        @Path("customerId") userId: String,
        @Path("receiptId") receiptId: String
    ): Response<ResponseBody>
}
