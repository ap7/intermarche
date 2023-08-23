package com.intermarche.moninter.data.network.order.marketplace.contact

import com.intermarche.moninter.data.network.order.marketplace.contact.entity.MessageRequestJson
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.MessageResponse
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.SendMessageResponse
import com.intermarche.moninter.domain.cart.CatalogType
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MkpSellerContactApi {

    @GET("/relation-client/v1/customers/{customerId}/orders/{orderId}/messages")
    suspend fun getMkpSellerContactMessages(
        @Path("customerId") customerId: String,
        @Path("orderId") orderId: String,
        @Query("catalog") catalog: String = CatalogType.MKP.toString(),
    ): MessageResponse

    @POST("/relation-client/v1/customers/{customerId}/orders/{orderId}/messages")
    suspend fun sendMkpSellerMessage(
        @Path("customerId") customerId: String,
        @Path("orderId") orderId: String,
        @Body messageRequestJson: MessageRequestJson,
    ): SendMessageResponse
}
