package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice

interface ShoppingCart : Iterable<Item> {
    val totalPrice: Double
    val countUnique: Int
    val countTotal: Int

    fun clear()

    fun setItems(items: Collection<Item>)

    fun getItems(): Collection<Item>

    fun addOrUpdate(product: Product, units: Int): Item

    fun delete(product: Product)

    operator fun get(ean13: String): Item?

    fun contains(ean13: String): Boolean

    fun addListener(listener: OnShoppingCartChangeListener)
    fun removeListener(listener: OnShoppingCartChangeListener)

    data class Item(val product: Product,
                    val quantity: Int,
                    val price: Double,
                    val units: Int) {

        companion object {
            fun create(product: Product, units: Int): Item {
                val quantity = product.minQuantity + product.quantityInterval * (units - 1)
                return Item(product,
                            quantity,
                            product.computePrice(quantity),
                            units)
            }
        }
    }

    interface OnShoppingCartChangeListener {
        fun onProductAdded(product: Product)
        fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int)
        fun onClear(items: Collection<Item>)
        fun onReset(items: Collection<Item>)
    }

}

fun ShoppingCart.add(product: Product): Item {
    val existingUnits = get(product.ean13)?.units ?: 0
    return addOrUpdate(product, existingUnits + 1)
}