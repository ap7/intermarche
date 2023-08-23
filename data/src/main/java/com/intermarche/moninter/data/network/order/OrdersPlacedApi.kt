package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.data.network.order.entity.CancelMkpOrderRequest
import io.reactivex.Completable
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.http.Url

interface OrdersPlacedApi {

    @Suppress("LongParameterList")
    @GET("/commandes/v2/consommateurs/{idConsommateur}/commandes")
    fun ordersPlaced(
        @Path("idConsommateur") accountId: String,
        @Query("enCours") withOnGoing: Boolean,
        @Query("historique") withFulfilled: Boolean,
        @Query("articles") withProductDetails: Boolean,
        @Query("withPdv") withStoreDetails: Boolean,
        @Query("adresses") withBillingAddress: Boolean,
        @Query("nombre") resultsNumber: Int,
        @Query("numeroPDV") pdvId: String,
        @Query("nbMois") numberOfMonths: Int?,
        @Query("annee") year: Int?,
    ): Single<OrdersPlacedResponse>

    @DELETE("/commandes/v2/consommateurs/{idConsommateur}/commandes/{numeroCommande}")
    fun cancelOrder(
        @Path("idConsommateur") accountId: String,
        @Path("numeroCommande") orderNumber: String,
    ): Completable

    @POST("commandes/v1/customers/{customerId}/orders/fetch")
    fun fetchPlacedOrderPage(
        @Path("customerId") accountId: String,
        @Body request: OrderPlacedPageRequest,
    ): Single<OrderPlacedPageResponseJson>

    @GET("commandes/v1/customers/{customerId}/sub_orders/{subOrderId}")
    suspend fun fetchMkpOrderDetailsOrderPage(
        @Path("customerId") accountId: String,
        @Path("subOrderId") subOrderId: String,
    ): OrderPlacedV2Json

    @PUT("commandes/v1/customers/{customerId}/sub_orders/{subOrderId}/cancel")
    suspend fun cancelMkpOrder(
        @Path("customerId") accountId: String,
        @Path("subOrderId") subOrderId: String,
        @Body request: CancelMkpOrderRequest,
    ): Response<Unit>

    @GET("commandes/v1/consommateurs/{customerId}/commandes/{orderId}")
    suspend fun getItmOrderDetail(
        @Path("customerId") accountId: String,
        @Path("orderId") orderId: String,
        @Query("numeroPDV") pdvId: String,
    ): OrdersPlacedResponse.OrderPlacedJson

    @Headers("accept:application/pdf")
    @Streaming
    @GET("commandes/v1/customers/{customerId}/sub_orders/{subOrderId}/invoices/{invoiceId}")
    suspend fun downloadMkpInvoice(
        @Path("customerId") accountId: String,
        @Path("subOrderId") subOrderId: String,
        @Path("invoiceId") invoiceId: String,
    ): Response<ResponseBody>

    @Headers("accept:application/pdf")
    @Streaming
    @GET
    suspend fun downloadItmInvoice(
        @Url invoiceUrl: String,
    ): Response<ResponseBody>

    @PUT("commandes/v1/customers/{customerId}/sub_orders/{subOrderId}/receive")
    suspend fun confirmOrderReception(
        @Path("customerId") accountId: String,
        @Path("subOrderId") orderId: String,
    )
}
