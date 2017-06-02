package com.intermarche.moninter.data

interface ShoppingCart {
    val total: Double

    fun add(product: Product): Item

    fun remove(ean13: String): Item?

    fun get(ean13: String): Item?

    fun contains(ean13: String): Boolean

    fun getAll(): Collection<ShoppingCart.Item>

    data class Item(val product: Product,
                    val quantity: Int,
                    val price: Double)
}

