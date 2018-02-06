package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import io.reactivex.Single

class NetworkCheckoutRepository(private val checkoutApi: CheckoutApi, private val cartSyncer: NetworkShoppingCartSyncer) : CheckoutRepository {
    override fun placeOrder(order: OrderPlacement): Single<OrderRecap> {
        return cartSyncer.observeLastSynchronizationResult()
                .firstOrError()
                .flatMap { cartSnapshot ->
                    checkoutApi.placeOrder(order.toJson(cartSnapshot.toJson()!!)).map { orderResponse ->
                        orderResponse.toOrderRecap()
                    }
                }
    }

    override fun getDeliveryMethods(storeId: String): Single<DeliveryMethods> {
        return cartSyncer.observeLastSynchronizationResult()
                .firstOrError()
                .flatMap { cartSnapshot ->
                    checkoutApi.getDeliveryMethods(CheckoutRequestJson(ShoppingCartJson(cartSnapshot.toJson(), listOf()), storeId)).map { response ->
                        response.toCheckoutMethods()
                    }
                }
    }
}