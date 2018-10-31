package com.intermarche.moninter.data.cart

import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.Single

class LocalShoppingCart(private val shoppingCartRepository: LocalShoppingCartRepository, private val syncer: ShoppingCartSyncer) : ShoppingCart {

    /**
     * Compute price based on composite rules :
     * - existence of a price per item, only when computed by server
     * - existence of a global cart price, computed by server for a given set of items
     * - existence of a local product/item price, computed locally
     */
    override val totalPrice: Double
        get() {
            val allItems = shoppingCartRepository.getAll()
            val snapshot = shoppingCartRepository.snapshot

            val snapshotQuantitiesPerEans = snapshot?.syncedItems?.associate { it.productId to it.quantity }
            if (snapshot == null || !allItems.containsSnapshot(snapshotQuantitiesPerEans!!)) {
                // Snapshot does not exist or some of its contents has been removed from basket => recompute locally
                return allItems.sumByDouble { it.price }
            }

            // Complex case : combine server global price with individual items in basket
            val snapshotPrice = snapshot.price
            val additionalPrice = allItems.sumByDouble { item ->
                val quantityInSnapshot = snapshotQuantitiesPerEans[item.product.ean13] ?: 0
                when {
                    quantityInSnapshot == 0 -> item.price
                    quantityInSnapshot == item.quantityIncrementCount -> 0.0
                    quantityInSnapshot < item.quantityIncrementCount -> item.product.computePrice(item.quantityIncrementCount - quantityInSnapshot)
                    else -> throw IllegalStateException("All snapshot items should be at least contained in the cart at that step, so quantityInSnapshot cannot be superior to quantity in cart !")
                }
            }

            return snapshotPrice + additionalPrice
        }

    override val countUnique: Int
        get() = shoppingCartRepository.getAll().size

    override val countTotal: Int
        get() = shoppingCartRepository.getAll().map { it.quantityIncrementCount }.sum()

    override fun clear() {
        shoppingCartRepository.clearBasket()
        syncer.notifyChange()
    }

    override fun getItems(): Collection<Item> = shoppingCartRepository.getAll()

    override fun observeItems(): Observable<Collection<Item>> =
            shoppingCartRepository
                    .changes
                    .map { getItems() }
                    .startWith(getItems())
                    .distinctUntilChanged()
                    .subscribeOn(ItmSchedulers.computation())

    override fun addOrUpdate(product: Product, units: Int, needsValorization: Boolean): Item {
        val substitutable = product.isSubstitutable // TODO update rule
        val item = shoppingCartRepository.addOrUpdate(product, units, substitutable)//TODO Units
        syncer.notifyChange()
        return item
    }

    override fun delete(product: Product, needsValorization: Boolean) {
        shoppingCartRepository.delete(product.ean13)
        syncer.notifyChange()
    }

    override fun delete(products: List<Product>, needsValorization: Boolean) {
        products.forEach { delete(it, needsValorization) }
    }

    override fun updateSubstitutionStatus(productsIdToSubstitutionStatus: List<Pair<String, Boolean>>) {
        productsIdToSubstitutionStatus.forEach {
            shoppingCartRepository[it.first]?.let { item ->
                shoppingCartRepository.addOrUpdate(item.product, item.quantityIncrementCount, it.second)
            }
        }
        syncer.notifyChange()
    }

    override fun syncForCheckout(): Single<PreOrderStatus> {
        return syncer.forceSyncNow(valorisationNeeded = true)
                .map {
                    if (it is FilledSynchronizedItems) {
                        PreOrderStatus(getItems().toList(), it.totalLoyaltyCardBenefit, it.totalDiscount)
                    } else {
                        throw EmptyShoppingCartException()
                    }
                }
    }


    override fun get(ean13: String): Item? = shoppingCartRepository[ean13]

    override fun iterator(): Iterator<Item> = getItems().iterator()

    override fun disconnect() {
        shoppingCartRepository.drop()
    }
}


/**
 * Tells if the collection of items contains all items in the snapshot (provided as argument)
 */
private fun Collection<Item>.containsSnapshot(snapshotQuantitiesPerEans: Map<String, Int>): Boolean {
    val itemsInBasket = this.associate { it.product.ean13 to it.quantityIncrementCount }
    return snapshotQuantitiesPerEans.all { (key, value) ->
        itemsInBasket[key]?.let { it >= value } ?: false
    }
}