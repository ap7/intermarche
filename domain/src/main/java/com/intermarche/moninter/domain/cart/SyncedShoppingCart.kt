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
        syncEvent(product, quantity, product.isSubstitutable)
    }

    override fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int) {
        val item = get(product.ean13)
        syncEvent(product, newQuantity - previousQuantity, item?.acceptsSubstitution ?: product.isSubstitutable)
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

    /*override fun onProductSubstitutionStatusUpdate(product: Product, acceptsSubstitution: Boolean) {
        //TODO Useful later to update each cart element
    }*/

    override fun onCartSubstitutionStatusUpdate(items: Collection<Item>, acceptsSubstitution: Boolean) {
        syncCartSubstitutionEvent(items, acceptsSubstitution)
    }

    //================================================
    // Private
    //================================================

    private fun syncEvent(product: Product, quantity: Int, acceptsSubstitution: Boolean) {
        val event = Event.CartEvent(productId = product.ean13,
                                    productPrivateData = product.privateData,
                                    quantityDiff = quantity,
                                    acceptsSubstitution = acceptsSubstitution,
                                    needsValorization = needsValorization)
        needsValorization = false
        syncer.newShoppingCartEvent(ShoppingCartEvent(event))
    }

    private fun syncEvents(oldToNewItems: Collection<Pair<Item, Item>>, date: LocalDateTime) {
        val items = oldToNewItems.map { (old, new) ->
            ShoppingCartEvent(Event.CartEvent(productId = new.product.ean13,
                                              productPrivateData = new.product.privateData,
                                              quantityDiff = new.quantityIncrementCount - old.quantityIncrementCount,
                                              needsValorization = needsValorization,
                                              acceptsSubstitution = new.acceptsSubstitution,
                                              date = date))

        }
        needsValorization = false
        syncer.newShoppingCartEvents(items)
    }

    /* private fun syncCartSubstitutionEvent(acceptsSubstitution: Boolean) {
         val event = Event.CartSubstitutionEvent(acceptsSubstitution)
         needsValorization = false
         syncer.newShoppingCartEvent(ShoppingCartEvent(event))
     }*/

    private fun syncCartSubstitutionEvent(items: Collection<Item>, acceptsSubstitution: Boolean) {
        syncer.newShoppingCartEvents(items.map {
            ShoppingCartEvent(Event.SubstitutionEvent(productId = it.product.ean13,
                                                      needsValorization = true,
                                                      productPrivateData = it.product.privateData,
                                                      acceptsSubstitution = acceptsSubstitution))
        })
    }
}


