package com.intermarche.moninter.data.cart

import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.Single

class LocalShoppingCart(private val shoppingCartRepository: LocalShoppingCartRepository, private val syncer: ShoppingCartSyncer) : ShoppingCart {
    override val totalPrice: Double
        get() = shoppingCartRepository.getAll().map { it.price }.sum()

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