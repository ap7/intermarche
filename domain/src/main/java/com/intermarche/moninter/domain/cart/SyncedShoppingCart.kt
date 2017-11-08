package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.RxBus
import com.intermarche.moninter.domain.SignInEvent
import com.intermarche.moninter.domain.SignOutEvent
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SyncerEvent
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SyncerEvent.ShoppingCartEvent
import com.intermarche.moninter.domain.product.Product

class SyncedShoppingCart(private val shoppingCart: ShoppingCart,
                         private val syncer: ShoppingCartSyncer,
                         eventBus: RxBus) : ShoppingCart by shoppingCart, OnShoppingCartChangeListener {

    init {
        shoppingCart.addListener(this)
        syncer.observeSynchronizedItems().subscribe(this::setItems)

        eventBus.observe().filter { it is SignInEvent || it is SignOutEvent }.subscribe {
            when (it) {
                is SignInEvent -> syncer.newEvent(SyncerEvent.TriggerSyncEvent(false))
                is SignOutEvent -> syncer.newEvent(SyncerEvent.TriggerSyncEvent(true))
            }
        }
    }

    override fun onProductAdded(product: Product) {
        syncEvent(product, 1)
    }

    override fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int) {
        syncEvent(product, newQuantity - previousQuantity)
    }

    override fun onClear(items: Collection<Item>) {
        items.forEach { syncEvent(it, 0 - it.units) }
    }

    override fun onReset(items: Collection<Item>) {
        //Do nothing since this is called right after sync
    }

    private fun syncEvent(item: Item, quantity: Int) = syncEvent(item.product, quantity)

    private fun syncEvent(product: Product, quantity: Int) {
        syncer.newEvent(ShoppingCartEvent(Event(product.ean13, product.privateData, quantity)))
    }
}

