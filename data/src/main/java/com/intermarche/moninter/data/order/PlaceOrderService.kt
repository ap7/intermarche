package com.intermarche.moninter.data.order

import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.checkout.OrderRequestJson.CustomerInfosJson
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.data.network.checkout.toOrderPaymentRedirection
import com.intermarche.moninter.data.network.checkout.toOrderRecap
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

class PlaceOrderService(
    private val shoppingCartRepository: ShoppingCartRepository,
    private val checkoutApi: CheckoutApi,
    private val cartSyncer: ShoppingCartSyncer,
    private val onlinePreferences: OnlinePreferences
) {

    fun placeOrder(
        order: OrderPlacement,
        onOrderPlaced: ((String) -> Unit)? = null
    ): Single<OrderRecap> =
        shoppingCartRepository.getElementsForSync(true)
            .flatMap { (snapshot) ->
                when (snapshot) {
                    null -> Single.error(IllegalStateException("Should not happen, snapshot should be filled"))
                    else ->
                        checkoutApi
                            .placeOrder(
                                order.toJson(
                                    snapshot.toJson(),
                                    ZonedDateTime.now().toOffsetDateTime().toString(),
                                    customerInfosJson = getCustomerInfo(onlinePreferences)
                                )
                            )
                            .map { orderResponse ->
                                orderResponse.toOrderRecap(
                                    shoppingCartRepository.cartId,
                                    shoppingCartRepository.getAll(ITM).toList()
                                )
                            }
                }
            }
            .map {
                onOrderPlaced?.invoke(it.orderId)
                it
            }
            .flatMap { orderRecap ->
                cartSyncer.clearData(ITM)
                    .toSingleDefault(orderRecap)
            }

    fun placeOrderWithPayment(
        order: OrderPlacement,
        isPaylineEnabled: Boolean = false
    ): Single<OrderPaymentRedirection> =
        shoppingCartRepository.getElementsForSync(true)
            .flatMap { (snapshot) ->
                when (snapshot) {
                    null -> Single.error(RuntimeException("Should not happen, snapshot should be filled"))
                    else -> checkoutApi.placeOrder(
                        order.toJson(
                            snapshot.toJson(),
                            ZonedDateTime.now().toOffsetDateTime().toString(),
                            isPaylineEnabled,
                            customerInfosJson = getCustomerInfo(onlinePreferences)
                        )
                    ).map { orderResponse ->
                        orderResponse.toOrderPaymentRedirection(
                            shoppingCartRepository.cartId,
                            shoppingCartRepository.getAll(ITM).toList()
                        )
                    }
                }
            }

    fun orderWasPaid(): Completable = cartSyncer.clearData(ITM)
}

private fun getCustomerInfo(onlinePreferences: OnlinePreferences): CustomerInfosJson? {
    val firstName = onlinePreferences.getAccount()?.firstName ?: ""
    val lastName = onlinePreferences.getAccount()?.lastName ?: ""
    return CustomerInfosJson(firstName, lastName)
}

private fun CartSnapshot.toJson() = LastSynchronizedShoppingCartJson(
    lastSyncDate,
    this.syncedItems.map {
        ItemJson(
            ProductJson(it.productId, emptyList(), it.privateData),
            it.quantity,
            it.comment,
            it.acceptSubstitution
        )
    }
)
