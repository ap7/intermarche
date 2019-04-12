package com.intermarche.moninter.data.network.order

import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OrdersPlacedApi {

    @GET("/commandes/v2/consommateurs/{idConsommateur}/commandes")
    fun ordersPlaced(@Path("idConsommateur") accountId: String,
                     @Query("enCours") withOnGoing: Boolean = true,
                     @Query("historique") withFulfilled: Boolean = false,
                     @Query("articles") withProductDetails: Boolean,
                     @Query("withPdv") withStoreDetails: Boolean,
                     @Query("adresses") withBillingAddress: Boolean,
                     @Query("nombre") resultsNumber: Int = 10,
                     @Query("numeroPDV") pdvId: String): Single<OrdersPlacedResponse>

    @DELETE("/commandes/v2/consommateurs/{idConsommateur}/commandes/{numeroCommande}")
    fun cancelOrder(@Path("idConsommateur") accountId: String,
                    @Path("numeroCommande") orderNumber: String): Completable

}