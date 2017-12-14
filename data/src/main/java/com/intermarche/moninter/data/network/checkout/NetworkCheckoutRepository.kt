package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import io.reactivex.Single

class NetworkCheckoutRepository(private val checkoutApi: CheckoutApi, private val cartSyncer: NetworkShoppingCartSyncer) : CheckoutRepository {

    override fun getDeliveryMethods(storeId: String): Single<CheckoutMethods> {
        return cartSyncer.observeLastSynchronizedItems().firstOrError().flatMap { cartSnapshot ->
            checkoutApi.getDeliveryMethods(CheckoutRequest(ShoppingCartJson(cartSnapshot.toJson(), listOf()), storeId)).map { response ->
                response.toCheckoutMethods()
            }
        }
    }
}