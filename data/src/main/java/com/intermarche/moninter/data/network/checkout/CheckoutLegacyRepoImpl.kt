package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.checkout.OrderRequestJson.CustomerInfosJson
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutLegacyRepo
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.checkout.OrderResponseLegacy
import com.intermarche.moninter.domain.checkout.newcheckout.CustomerInfo
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

class CheckoutLegacyRepoImpl(
        private val checkoutApi: CheckoutApi) : CheckoutLegacyRepo {


    override fun placeOrder(order: OrderPlacement,
                            cartSnapshot: CartSnapshot,
                            customerInfo: CustomerInfo): Single<OrderResponseLegacy> {

        val orderRequestJson = order.toJson(
                cartSnapshot.toJson(),
                ZonedDateTime.now().toOffsetDateTime().toString(),
                FeatureFlippingConfig.isPaylineEnabled(),
                CustomerInfosJson(customerInfo.firstName ?: "", customerInfo.lastName ?: ""))

        return checkoutApi.placeOrder(orderRequestJson).map {
            OrderResponseLegacy(it.orderNumber, it.url)
        }
    }

    private fun CartSnapshot.toJson() = LastSynchronizedShoppingCartJson(lastSyncDate, this.syncedItems.map { ItemJson(ProductJson(it.productId, emptyList(), it.privateData), it.quantity, it.comment, it.acceptSubstitution) })

}