package com.intermarche.moninter.data.network.order

import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OrdersPlacedApi {

    @GET("/commandes/v1/consommateurs/{rcId}/commandes")
    fun ordersPlaced(@Path("rcId") accountId: String,
                     @Query("enCours") withOnGoing: Boolean,
                     @Query("historique") withFulfilled: Boolean,
                     @Query("articles") withProductDetails: Boolean,
                     @Query("withPdv") withStoreDetails: Boolean,
                     @Query("adresses") withBillingAddress: Boolean,
                     @Query("nombre") resultsNumber: Int): Single<OrdersPlacedResponse>

    @DELETE("/commandes/v1/consommateurs/{rcId}/commandes/{orderNumber}")
    fun cancelOrder(@Path("rcId") accountId: String,
                    @Path("orderNumber") orderNumber: String): Completable

}