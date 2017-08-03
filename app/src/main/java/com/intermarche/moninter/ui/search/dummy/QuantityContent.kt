package com.intermarche.moninter.ui.search.dummy

import com.intermarche.moninter.data.Product.ProductType
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.utils.QuantityFormatter
import java.util.HashMap
import java.util.Locale

object QuantityContent {

    class Item(val id: Int, val label: String) {

        override fun toString(): String {
            return label
        }
    }

    fun getItems(minQuantity: Int, maxQuantity: Int,
                 type: ProductType, step: Int,
                 ratio: Int, unit: String): List<QuantityContent.Item> {

        return synchronized(this) {
            val items: MutableList<Item> = mutableListOf()
            items.add(Item(0, "0"))
            when (type) {
                PU -> (minQuantity..maxQuantity step step).mapTo(items) { Item(it, "$it") }
                PUP -> (minQuantity..maxQuantity step step).mapTo(items) {
                    if (it != minQuantity)
                        Item(it, "${QuantityFormatter.format(Locale.getDefault(),
                                                             it.toDouble() / ratio)}k$unit")
                    else Item(it, "${QuantityFormatter.format(Locale.getDefault(), it.toDouble())}$unit")
                }
            }

        }

    }
}
