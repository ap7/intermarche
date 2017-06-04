package com.intermarche.moninter.data

import com.intermarche.moninter.data.ShoppingCart.Item
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

object ConcurrentShoppingCart : ShoppingCart {


    private val lock = ReentrantReadWriteLock()
    private val shoppingCart = MemoryShoppingCart()

    override val total: Double
        get() = lock.read { shoppingCart.total }

    override val size: Int
        get() = lock.read { shoppingCart.size }


    override fun add(product: Product): Item {
        return lock.write { shoppingCart.add(product) }
    }

    override fun remove(ean13: String): Item? {
        return lock.write { shoppingCart.remove(ean13) }
    }

    override fun get(ean13: String): Item? {
        return lock.read { shoppingCart.get(ean13) }
    }

    override fun contains(ean13: String): Boolean {
        return lock.read { shoppingCart.contains(ean13) }
    }

    override fun iterator(): Iterator<Item> {
        return lock.read { shoppingCart.iterator() }
    }
}