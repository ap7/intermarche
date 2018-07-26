package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.product.isAvailable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

class MemoryShoppingCart(items: Collection<Item>) : ShoppingCart {

    private val listeners = CopyOnWriteArrayList<OnShoppingCartChangeListener>()

    private val items = ConcurrentHashMap<String, Item>()
    private val lock = ReentrantReadWriteLock()

    override var totalDiscount: Double? = null
        private set
    override var totalLoyaltyCardBenefit: Double? = null
        private set

    override var totalPrice: Double = 0.0
        private set(value) {
            field = Math.round(value * 100.0) / 100.0
        }

    override val countUnique: Int
        get() = lock.read { items.count { it.value.product.isAvailable } } //TODO Create test
    override var countTotal: Int = 0
        private set

    override var hasContentChanged: Boolean = false
        private set

    override var acceptsSubstitution: Boolean = true
        private set

    init {
        setItems(items)
    }

    override fun get(ean13: String) = lock.read { items[ean13] }

    override fun contains(ean13: String) = lock.read { get(ean13) != null }

    override fun addOrUpdate(product: Product, units: Int, needsValorization: Boolean): Item {
        require(units > 0) { "Units should be 1 or greater. If you want to remove a product use 'delete()'" }

        val (oldItem, newItem) = lock.write {
            val oldItem = removeProduct(product.ean13)
            val newItem = addOrUpdateProduct(product, units, oldItem?.acceptsSubstitution
                    ?: product.isSubstitutable) //TODO test substitution
            oldItem to newItem
        }

        if (oldItem == null) {
            listeners.forEach { it.onProductAdded(product, newItem.quantityIncrementCount) }
        } else {
            listeners.forEach { it.onProductUpdated(product, oldItem.quantityIncrementCount, newItem.quantityIncrementCount) }
        }
        return newItem
    }

    override fun delete(product: Product, needsValorization: Boolean) {
        lock.write { removeProduct(product.ean13) }?.also { oldItem ->
            listeners.forEach { it.onProductUpdated(product, oldItem.quantityIncrementCount, 0) }
        }
    }

    override fun delete(products: List<Product>, needsValorization: Boolean) {
        lock.write { removeProducts(products) }.also { oldItems ->
            listeners.forEach { it.onProductsUpdated(oldItems.map { it to it.copy(quantityIncrementCount = 0) }) }
        }
    }

    //TODO Useful when activating substitution
    override fun updateSubstitutionStatus(products: List<Product>, acceptsSubstitution: Boolean) {
        /*lock.write {
            //TODO Useful later to update each cart element
            products.forEach {
                items[it.ean13]?.let {
                    if (it.product.isSubstitutable && it.acceptsSubstitution) it.copy(acceptsSubstitution = acceptsSubstitution)
                }
            }
            this.acceptsSubstitution = acceptsSubstitution
            listeners.forEach { it.onCartSubstitutionStatusUpdate(getItems().filter { it.product.isSubstitutable }, acceptsSubstitution) }
        }*/
    }

    override fun updateCartSubstitutionStatus(acceptsSubstitution: Boolean) {
        lock.write {
            getItems().filter { it.product.isSubstitutable }.apply {
                val substitutableItems = mutableListOf<Item>()
                forEach { item ->
                    item.copy(acceptsSubstitution = acceptsSubstitution).also {
                        items[item.product.ean13] = it
                        substitutableItems.add(it)
                    }
                }
                this@MemoryShoppingCart.acceptsSubstitution = acceptsSubstitution
                listeners.forEach { it.onCartSubstitutionStatusUpdate(substitutableItems, acceptsSubstitution) }
            }
        }
    }

    override fun getItems(): Collection<Item> = lock.read { items.values.toList() }

    override fun setItems(items: Collection<Item>,
                          totalLoyaltyCardBenefit: Double?,
                          totalDiscount: Double?) {
        lock.write {
            val previousItems = reset()
            hasContentChanged = !previousItems.isEqualTo(items)

            updateSubstitutionStatus(items)
            items.filter { it.product.isAvailableInStore }.forEach { item ->
                addOrUpdateProduct(item.product, item.quantityIncrementCount, item.acceptsSubstitution)
            }
            this.totalLoyaltyCardBenefit = totalLoyaltyCardBenefit
            this.totalDiscount = totalDiscount
            listeners.forEach { it.onReset(items) }
        }
    }

    override fun clear() {
        lock.write { reset() }
        listeners.forEach { it.onClear() }
    }

    override fun iterator(): Iterator<Item> = items.values.iterator()


    override fun addListener(listener: OnShoppingCartChangeListener) {
        listeners.add(listener)
    }

    override fun removeListener(listener: OnShoppingCartChangeListener) {
        listeners.remove(listener)
    }

    private fun removeProduct(ean13: String): Item? {
        return items[ean13]?.also {
            val oldProduct = it.product
            totalPrice -= it.price
            when (oldProduct.type) {
                PU -> countTotal -= it.quantityIncrementCount
                PPV, PVI, PUV, PUP -> countTotal--
            }
            items.remove(ean13)
        }
    }

    private fun removeProducts(products: List<Product>) =
            mutableListOf<Item>().apply { products.forEach { removeProduct(it.ean13)?.let { add(it) } } }

    private fun addOrUpdateProduct(product: Product, units: Int, acceptsSubstitution: Boolean): Item {
        val newItem = Item.create(product, units, acceptsSubstitution)
        when (newItem.product.type) {
            PU -> countTotal += newItem.quantityIncrementCount
            PPV, PVI, PUV, PUP -> countTotal++
        }
        totalPrice += newItem.price
        items[product.ean13] = newItem
        return newItem
    }

    private fun reset(): Collection<Item> {
        val oldItems = getItems()
        items.clear()
        totalPrice = 0.0
        countTotal = 0
        return oldItems
    }

    private fun updateSubstitutionStatus(items: Collection<Item>) {
        acceptsSubstitution = items.filter { it.product.isSubstitutable }.find { !it.acceptsSubstitution }?.acceptsSubstitution ?: true
    }

}
