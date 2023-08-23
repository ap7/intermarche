package com.intermarche.moninter.data.network.order.marketplace.rating

import com.intermarche.moninter.data.network.order.marketplace.rating.entity.RatingSubjectsResponseJson
import com.intermarche.moninter.domain.order.marketplace.rating.RatingToSend
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface MkpSellerRatingApi {

    @POST("/relation-client/v1/customers/{customerId}/orders/{orderId}/rating")
    suspend fun rateSeller(
        @Path("customerId") customerId: String,
        @Path("orderId") orderId: String,
        @Body ratingToSend: RatingToSend,
    )

    @GET("/relation-client/v1/ratings")
    suspend fun fetchRatingForm(): RatingSubjectsResponseJson
}
