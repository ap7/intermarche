package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface CheckoutApi {

    @POST("tunnelachat/v1/tunnelAchat/etape1RecuperationCreneaux")
    fun getDeliveryMethods(@Body request: CheckoutRequestJson, @Query("externalLad") lad: Boolean? = if (LocalFeatureFlipping.isLadEnabled()) true else null): Single<StoreDeliveryJson>

    @PUT("tunnelachat/v1/tunnelAchat/etape2TransformationPanierCommande")
    fun placeOrder(@Body request: OrderRequestJson): Single<OrderResponseJson>
}