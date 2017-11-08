package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.RxBus
import com.intermarche.moninter.domain.SignOutEvent
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import com.intermarche.moninter.domain.observe
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

class MemoryShoppingCart(items: Collection<Item>, eventBus: RxBus) : ShoppingCart {

    private val listeners = CopyOnWriteArrayList<OnShoppingCartChangeListener>()

    private val items = ConcurrentHashMap<String, Item>()

    init {
        setItems(items)
        eventBus.observe<SignOutEvent>().subscribe {
            clear(false)
        }
    }

    override var totalPrice: Double = 0.0
        private set(value) {
            field = Math.round(value * 100.0) / 100.0
        }

    override val countUnique: Int
        get() = items.size

    override var countTotal: Int = 0
        private set

    override fun setItems(items: Collection<Item>) {
        clear(false)
        items.forEach { item -> (0 until item.units).forEach { add(item.product, false) } }
        listeners.forEach { it.onReset(items) }
    }

    override fun get(ean13: String) = items[ean13]

    override fun contains(ean13: String) = get(ean13) != null

    override fun add(product: Product): Item = add(product, true)

    private fun add(product: Product, notify: Boolean): Item {
        val item = items[product.ean13]?.let {
            totalPrice -= it.price
            val newQuantity = it.quantity + product.quantityInterval
            val newPrice = product.computePrice(newQuantity)
            it.copy(quantity = newQuantity, price = newPrice, units = it.units + 1)
        } ?: ShoppingCart.Item(product,
                               product.minQuantity,
                               product.computePrice(product.minQuantity), 1)

        when (product.type) {
            PU -> countTotal++
            PPV, PVI, PUV, PUP -> if (!contains(product.ean13)) countTotal++
        }
        totalPrice += item.price
        return item.apply {
            items[product.ean13] = this
            if (notify) listeners.forEach { it.onProductAdded(product) }
        }
    }

    override fun update(ean13: String, units: Int): Item? = update(ean13, units, true)

    private fun update(ean13: String, units: Int, notify: Boolean): Item? {
        val item = items[ean13]
        return item?.let {
            val product = item.product
            totalPrice -= it.price
            when (product.type) {
                PU -> countTotal -= it.quantity
                PPV, PVI, PUV, PUP -> countTotal--
            }

            if (units == 0) {
                items.remove(ean13)
                null
            } else {
                when (product.type) {
                    PU -> countTotal += units
                    PPV, PVI, PUV, PUP -> countTotal++
                }
                val newQuantity = product.minQuantity + product.quantityInterval * (units - 1)
                val newPrice = product.computePrice(newQuantity)
                val newItem = it.copy(quantity = newQuantity, price = newPrice, units = units)
                items[ean13] = newItem
                totalPrice += newItem.price
                newItem
            }
        }.also { newItem ->
            if (notify) {
                item?.let { oldItem ->
                    listeners.forEach { it.onProductUpdated(oldItem.product, oldItem.units, newItem?.units ?: 0) }
                }
            }
        }
    }

    override fun getItems(): Collection<Item> {
        return items.values.toList()
    }

    override fun clear() {
        clear(true)
    }

    private fun clear(notify: Boolean) {
        val previousState = getItems()
        items.clear()
        totalPrice = 0.0
        countTotal = 0
        if (notify) listeners.forEach { it.onClear(previousState) }
    }


    override fun iterator(): Iterator<Item> = items.values.iterator()


    override fun addListener(listener: OnShoppingCartChangeListener) {
        listeners.add(listener)
    }

    override fun removeListener(listener: OnShoppingCartChangeListener) {
        listeners.remove(listener)
    }
}
