package com.intermarche.moninter.data.order

import com.intermarche.moninter.data.cart.CartSnapshot
import com.intermarche.moninter.data.cart.LocalShoppingCartRepository
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.data.network.checkout.toOrderPaymentRedirection
import com.intermarche.moninter.data.network.checkout.toOrderRecap
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import io.reactivex.Single

class PlaceOrderService(private val shoppingCartRepository: LocalShoppingCartRepository,
                        private val checkoutApi: CheckoutApi) {


    fun placeOrder(order: OrderPlacement): Single<OrderRecap> =
            shoppingCartRepository.getElementsForSync()
                    .flatMap { (snapshot) ->
                        when (snapshot) {
                            null -> Single.error(RuntimeException("Should not happen, snapshot should be filled"))
                            else -> checkoutApi
                                    .placeOrder(order.toJson(snapshot.toJson()))
                                    .map { orderResponse ->
                                        orderResponse.toOrderRecap(shoppingCartRepository.getAll().toList())
                                    }
                        }
                    }

    fun placeOrderWithPayment(order: OrderPlacement): Single<OrderPaymentRedirection> =
            shoppingCartRepository.getElementsForSync()
                    .flatMap { (snapshot) ->
                        when (snapshot) {
                            null -> Single.error(RuntimeException("Should not happen, snapshot should be filled"))
                            else -> checkoutApi.placeOrder(order.toJson(snapshot.toJson())).map { orderResponse ->
                                orderResponse.toOrderPaymentRedirection(shoppingCartRepository.getAll().toList())
                            }
                        }
                    }

}

private fun CartSnapshot.toJson() = LastSynchronizedShoppingCartJson(lastSyncDate, this.syncedItems.map { ItemJson(ProductJson(it.productId, it.privateData), it.quantity, it.acceptSubstitution) })
