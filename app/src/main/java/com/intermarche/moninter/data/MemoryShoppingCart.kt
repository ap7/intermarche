package com.intermarche.moninter.data

import com.intermarche.moninter.data.Product.ProductType.PPV
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.data.Product.ProductType.PUV
import com.intermarche.moninter.data.Product.ProductType.PVI
import com.intermarche.moninter.data.ShoppingCart.Item
import com.jakewharton.rxrelay2.BehaviorRelay
import io.reactivex.Observable
import java.util.Collections

class MemoryShoppingCart : ShoppingCart {

    private val items = hashMapOf<String, Item>()

    override var totalPrice: Double = 0.0
        private set(value) {
            field = Math.round(value * 100.0) / 100.0
        }

    override val countUnique: Int
        get() = items.size

    override var countTotal: Int = 0
        private set

    private val subjectRelay = BehaviorRelay.createDefault<Triple<Double, Int, Collection<Item>>>(
            Triple(totalPrice, countTotal, Collections.unmodifiableCollection(items.values))
    )

    override fun get(ean13: String) = items[ean13]

    override fun contains(ean13: String) = get(ean13) != null

    override fun add(product: Product): Item {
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
            subjectRelay.accept(Triple(totalPrice, countTotal, items.values))
        }
    }

    override fun remove(ean13: String): Item? {
        val item = items[ean13]
        return item?.let {
            totalPrice -= it.price
            val newQuantity = if (it.quantity == it.product.minQuantity) 0 else it.quantity - it.product.quantityInterval
            if (newQuantity == 0) {
                items.remove(ean13)
                countTotal--
                null
            } else {
                val newPrice = it.product.computePrice(newQuantity)
                totalPrice += newPrice
                if (item.product.type == PU) countTotal--
                it.copy(quantity = newQuantity, price = newPrice, units = it.units - 1).apply { items[ean13] = this }
            }
        }.apply { subjectRelay.accept(Triple(totalPrice, countTotal, items.values)) }
    }

    override fun update(ean13: String, units: Int): Item? {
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
                val newQuantity = product.quantityInterval * units
                val newPrice = product.computePrice(newQuantity)
                val newItem = it.copy(quantity = newQuantity, price = newPrice, units = units)
                items[ean13] = newItem
                totalPrice += newItem.price
                newItem

            }
        }.apply {
            subjectRelay.accept(Triple(totalPrice, countTotal, items.values))
        }
    }

    override fun observe(): Observable<Triple<Double, Int, Collection<Item>>> {
        return subjectRelay.publish().autoConnect()
    }

    override fun iterator(): Iterator<Item> = items.values.iterator()

}
