package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.ShoppingCartEvent
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import org.threeten.bp.LocalDateTime
import timber.log.Timber

class SyncedShoppingCart(private val shoppingCart: ShoppingCart,
                         networkInfoStream: NetworkInfoStream,
                         private val syncer: ShoppingCartSyncer,
                         private val userProfile: UserProfile,
                         private val lifecycleSyncer: AppLifecycleSyncer) : ShoppingCart by shoppingCart, OnShoppingCartChangeListener {

    private var needsValorization: Boolean = false

    init {
        shoppingCart.addListener(this)
        networkInfoStream.observeNetworkInfo()
                .filter { it.isConnected }
                .subscribe { lifecycleSyncer.processLifecycleEvent(AppLifecycleSyncer.Event.NetworkIsBack()) }
        syncer.observeSynchronizedItems()
                .subscribe {
                    setItems(items = it.items,
                             totalLoyaltyCardBenefit = it.totalLoyaltyCardBenefit,
                             totalDiscount = it.totalDiscount)
                }
    }

    //================================================
    // ShoppingCart delegation
    //================================================

    override fun addOrUpdate(product: Product,
                             units: Int,
                             needsValorization: Boolean): Item {
        this.needsValorization = needsValorization
        return shoppingCart.addOrUpdate(product, units, needsValorization)
    }

    override fun delete(product: Product, needsValorization: Boolean) {
        this.needsValorization = needsValorization
        shoppingCart.delete(product, needsValorization)
    }

    override fun delete(products: List<Product>, needsValorization: Boolean) {
        this.needsValorization = needsValorization
        shoppingCart.delete(products)
    }

    //================================================
    // OnShoppingCartChangeListener
    //================================================

    override fun onProductAdded(product: Product, quantity: Int) {
        syncEvent(product, quantity)
    }

    override fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int) {
        syncEvent(product, newQuantity - previousQuantity)
    }

    override fun onClear() {
        if (userProfile.containsAccount()) {
            syncer.clearShoppingCart(userProfile.getAuthProfile()!!.accountId)
                    .subscribeOn(ItmSchedulers.io())
                    .subscribe({
                                   //nothing to do
                               },
                               { Timber.e(it, "Failed to clear cart") })
        }
    }

    override fun onReset(items: Collection<Item>) {
        //Do nothing since this is called right after sync
    }

    override fun onProductsUpdated(oldToNewItems: Collection<Pair<Item, Item>>, date: LocalDateTime) {
        syncEvents(oldToNewItems, date)
    }

    //================================================
    // Private
    //================================================

    private fun syncEvent(product: Product, quantity: Int) {
        val event = Event(product.ean13, product.privateData, quantity, needsValorization)
        needsValorization = false
        syncer.newShoppingCartEvent(ShoppingCartEvent(event))
    }

    private fun syncEvents(oldToNewItems: Collection<Pair<Item, Item>>, date: LocalDateTime) {
        val items = oldToNewItems.map { (old, new) ->
            ShoppingCartEvent(Event(productId = new.product.ean13,
                                    productPrivateData = new.product.privateData,
                                    quantityDiff = new.quantityIncrementCount - old.quantityIncrementCount,
                                    needsValorization = needsValorization,
                                    date = date))

        }
        needsValorization = false
        syncer.newShoppingCartEvents(items)
    }
}


