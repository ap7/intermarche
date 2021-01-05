package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.Gson
import com.intermarche.moninter.data.cart.ProductEntity
import com.intermarche.moninter.data.network.ShoppingCartConflictFoundException
import com.intermarche.moninter.data.network.ShoppingCartNotSynced
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.toSynchronizedItems
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItemJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItemJson.ItemInfoJson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.MKP
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.newcheckout.DeliveriesRepository
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.utils.buildGson
import io.reactivex.Single

class DeliveriesRepositoryImpl(private val checkoutTunnelApi: CheckoutTunnelApi,
                               private val shoppingCartRepository: ShoppingCartRepository,
                               private val onlinePreferences: OnlinePreferences,
                               private val gson: Gson) : DeliveriesRepository {

    override fun getDeliveries(storeId: String): Single<FilledSynchronizedItems> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId
        return rcId?.let { customerId ->
            shoppingCartRepository.getElementsForSync(true)
                    .flatMap {
                        if (it.snapshot == null) {
                            Single.error(ShoppingCartNotSynced())
                        } else {
                            checkoutTunnelApi.getDeliveries(customerId = customerId, request = it.toJson(storeId))
                        }
                    }
                    .map { it.toSynchronizedItems() }
                    .doOnError { error ->
                        if (error is ShoppingCartConflictFoundException) {
                            error.synchronizedItems.let {
                                shoppingCartRepository.setSnapshotAfterSync(emptyList(), it, true)
                            }
                        }
                    }
        } ?: Single.error(Throwable("no account found"))
    }

    private fun ElementsForSync.toJson(storeId: String) = CheckoutRequestV2Json(
            lastSynchronizedDate = this.snapshot?.lastSyncDate,
            amount = this.snapshot?.price,
            numberItems = this.snapshot?.syncedItems?.count(),
            storeId = storeId,
            carts = this.snapshot?.syncedItems?.toCartsJson()
    )


    private fun List<SnapshotItem>.toCartsJson(): List<CartJson> {
        val listOfCarts = mutableListOf<CartJson>()
        val sellersList = this.mapNotNull { it.sellerId }.toSet()
        sellersList.map { sellerId ->
            val sellerItemsList = this.filter { it.sellerId == sellerId }.toList()
            listOfCarts.add(CartJson(cartType = if (sellerId == ITM_SELLER_ID) PDV else MKP,
                                     numberItems = sellerItemsList.count(),
                                     amount = sellerItemsList.sumByDouble { it.price }.round(),
                                     seller = CartSellerJson(sellerId, sellerItemsList.firstOrNull()?.sellerName
                                             ?: ""),
                                     products = sellerItemsList.map { it.toJson() }
            ))
        }
        return listOfCarts
    }

    private fun SnapshotItem.toJson() = ItemJson(
            itemId = itemId,
            itemParentId = itemParentId,
            quantity = quantity,
            itemInfo = toItemInfoJson(gson.fromJson(productJson, ProductEntity::class.java).benefitsJson))

    private fun toItemInfoJson(benefitsJson: String?): ItemInfoJson {
        return benefitsJson?.let {
            try {
                buildGson().fromJson(it, ItemInfoJson::class.java)
            } catch (e: Exception) {
                ItemInfoJson(emptyList())
            }
        } ?: ItemInfoJson(emptyList())
    }
}
