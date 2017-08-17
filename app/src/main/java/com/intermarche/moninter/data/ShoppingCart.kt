package com.intermarche.moninter.data

import com.intermarche.moninter.data.ShoppingCart.Item
import io.reactivex.Observable

interface ShoppingCart : Iterable<Item> {
    val totalPrice: Double
    val countUnique: Int
    val countTotal: Int

    fun add(product: Product): Item

    fun remove(ean13: String): Item?

    fun update(product: Product, units: Int): Item?

    fun get(ean13: String): Item?

    fun contains(ean13: String): Boolean

    fun observe(): Observable<Triple<Double, Int, Collection<Item>>>

    data class Item(val product: Product,
                    val quantity: Int,
                    val price: Double,
                    val units: Int)
}

