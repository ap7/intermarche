package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.ShoppingCartNotSynced
import com.intermarche.moninter.data.network.ValidationShoppingCartConflictFoundException
import com.intermarche.moninter.data.network.cart.EventJson.CartSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.EventJson.MkpQuantityEventJson
import com.intermarche.moninter.data.network.cart.EventJson.ProductCommentEventJson
import com.intermarche.moninter.data.network.cart.EventJson.ProductSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.EventJson.QuantityEventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType.CART_SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartEventType.CLEAR
import com.intermarche.moninter.domain.cart.CartEventType.COMMENT
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY_MKP
import com.intermarche.moninter.domain.cart.CartEventType.SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

class NetworkDeliveryMethodsRepository(private val checkoutApi: CheckoutApi,
                                       private val shoppingCartRepository: ShoppingCartRepository) : DeliveryMethodsRepository {

    override fun getDeliveryMethods(storeId: String): Single<DeliveryMethods> =
            shoppingCartRepository.getElementsForSync(true)
                    .flatMap {
                        if (it.snapshot == null) {
                            Single.error(ShoppingCartNotSynced())
                        } else {
                            checkoutApi.getDeliveryMethods(it.toJson(storeId))}
                    }
                    .map { it.toCheckoutMethods() }
                    .doOnError { t ->
                        if (t is ValidationShoppingCartConflictFoundException) {
                            t.deliveryMethods?.shoppingCart?.let {
                                shoppingCartRepository.setSnapshotAfterSync(emptyList(), it, true)

                            }
                        }
                    }


}

// FIXME factorize rules for sync : make sure it has retroaction on local repo, and take care of CLEAR events

private fun ElementsForSync.toJson(storeId: String) = CheckoutRequestJson(
        shoppingCart = ShoppingCartJson(
                cartSnapshot = this.snapshot?.toJson(),
                events = this.events.map { it.toJson() },
                dateClient = ZonedDateTime.now().toOffsetDateTime().toString()
        ),
        storeId = storeId
)

private fun CartEvent.toJson() = when (type) {
    QUANTITY -> QuantityEventJson(
            productId = productId,
            privateData = productPrivateData,
            quantityDiff = quantityDiff,
            modificationDate = date
    )

    SUBSTITUTION -> ProductSubstitutionEventJson(
            productId = productId,
            privateData = productPrivateData,
            acceptsSubstitution = acceptsSubstitution,
            modificationDate = date
    )

    CART_SUBSTITUTION -> CartSubstitutionEventJson(
            modificationDate = date,
            acceptsSubstitution = acceptsSubstitution
    )
    COMMENT -> ProductCommentEventJson(
            productId = productId,
            privateData = productPrivateData,
            comment = comment,
            modificationDate = date
    )
    QUANTITY_MKP -> MkpQuantityEventJson(
            offerId = offerId,
            quantityIncrementation = 1,
            quantityCount = quantityCount ?: 0,
            modificationDate = date,
            productId = productId
    )


    CLEAR -> throw IllegalStateException("Clear event should not be sent to server for sync.")
}


private fun CartSnapshot.toJson() = LastSynchronizedShoppingCartJson(
        lastSynchronizedDate = lastSyncDate,
        products = this.syncedItems.map { it.toJson() }

)

private fun SnapshotItem.toJson() = ItemJson(
        product = ProductJson(productId, offers = offers ?: emptyList(), privateData = privateData),
        acceptsSubstitution = acceptSubstitution,
        quantity = quantity,
        comment = comment)
