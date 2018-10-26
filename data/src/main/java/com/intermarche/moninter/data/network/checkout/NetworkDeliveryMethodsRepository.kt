package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.cart.CartEvent
import com.intermarche.moninter.data.cart.CartSnapshot
import com.intermarche.moninter.data.cart.ElementsForSync
import com.intermarche.moninter.data.cart.LocalShoppingCartRepository
import com.intermarche.moninter.data.cart.SnapshotItem
import com.intermarche.moninter.data.network.cart.EventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import io.reactivex.Single

class NetworkDeliveryMethodsRepository(private val checkoutApi: CheckoutApi,
                                       private val shoppingCartRepository: LocalShoppingCartRepository) : DeliveryMethodsRepository {

    override fun getDeliveryMethods(storeId: String): Single<DeliveryMethods> =
            shoppingCartRepository.getElementsForSync()
                    .flatMap { checkoutApi.getDeliveryMethods(it.toJson(storeId)) }
                    .map { it.toCheckoutMethods() }

}

private fun ElementsForSync.toJson(storeId: String) = CheckoutRequestJson(
        shoppingCart = ShoppingCartJson(
                cartSnapshot = this.snapshot?.toJson(),
                events = this.events.map { it.toJson() }
        ),
        storeId = storeId
)

private fun CartEvent.toJson() = EventJson(
        productId = productId,
        privateData = productPrivateData,
        acceptsSubstitution = acceptsSubstitution,
        quantityDiff = quantityDiff,
        modificationDate = date
)

private fun CartSnapshot.toJson() = LastSynchronizedShoppingCartJson(
        lastSynchronizedDate = lastSyncDate,
        products = this.syncedItems.map { it.toJson() }

)

private fun SnapshotItem.toJson() = ItemJson(
        product = ProductJson(productId, privateData),
        acceptsSubstitution = acceptSubstitution,
        quantity = quantity
)
