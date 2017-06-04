package com.intermarche.moninter.data

import com.intermarche.moninter.data.ShoppingCart.Item

class MemoryShoppingCart : ShoppingCart {

    private val shoppingCart = hashMapOf<String, Item>()

    override var total: Double = 0.0
        private set

    override val size: Int
        get() = shoppingCart.size

    override fun get(ean13: String) = shoppingCart[ean13]

    override fun contains(ean13: String) = get(ean13) != null

    override fun add(product: Product): Item {
        val item = shoppingCart[product.ean13]?.let {
            total -= it.price
            val newQuantity = it.quantity + product.quantityInterval
            val newPrice = product.computePrice(newQuantity)
            it.copy(quantity = newQuantity, price = newPrice)
        } ?: ShoppingCart.Item(product,
                               product.minQuantity,
                               product.price)

        total += item.price
        return item.apply { shoppingCart[product.ean13] = this }
    }

    override fun remove(ean13: String): Item? {
        val item = shoppingCart[ean13]
        return item?.let {
            total -= it.price
            val newQuantity = if (it.quantity == it.product.minQuantity) 0 else it.quantity - it.product.quantityInterval
            if (newQuantity == 0) {
                shoppingCart.remove(ean13)
                null
            } else {
                val newPrice = it.product.computePrice(newQuantity)
                total += newPrice
                it.copy(quantity = newQuantity, price = newPrice).apply { shoppingCart[ean13] = this }
            }
        }
    }

    override fun iterator(): Iterator<Item> = shoppingCart.values.iterator()

}
