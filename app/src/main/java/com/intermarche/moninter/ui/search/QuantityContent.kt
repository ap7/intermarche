package com.intermarche.moninter.ui.search

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.data.Product
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.utils.QuantityFormatter
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import java.util.Locale

object QuantityContent {

    @Parcel(Parcel.Serialization.BEAN)
    class Item @ParcelConstructor constructor(val units: Int, val label: String) {

        override fun toString(): String {
            return label
        }
    }

    fun getItems(context: Context, product: Product): List<Item> {
        return synchronized(this) {
            val items: MutableList<Item> = mutableListOf()
            product.apply {
                items.add(Item(0, "0"))
                val msg: String?
                val max: Int
                var i = 0
                var footer: Item? = null
                when (type) {
                    PU -> {
                        if (stock < maxQuantity) {
                            max = stock
                            if (stock >= 10) {
                                msg = context.resources.getQuantityString(R.plurals.quantity_picker_insufficient_stock, stock, stock)
                                footer = Item(-1, msg)
                            }
                        } else max = maxQuantity
                        (minQuantity..max step quantityInterval).mapTo(items) {
                            i++
                            Item(i, "$it")
                        }
                    }
                    PUP -> {
                        if (stock * quantityInterval < maxQuantity) {
                            max = stock * quantityInterval
                            if (stock >= 10) {
                                msg = context.resources.getQuantityString(R.plurals.quantity_picker_insufficient_stock, stock, stock)
                                footer = Item(-1, msg)
                            }
                        } else max = maxQuantity

                        (minQuantity..max step quantityInterval).mapTo(items) {
                            i++
                            Item(i, QuantityFormatter.formatQuantity(Locale.getDefault(), it,
                                                                     quantityInterval,
                                                                     measureUnitCalculated.ratio,
                                                                     measureUnit.code))
                        }
                    }
                }
                footer?.let { items.add(it) }
            }
            items
        }

    }

}
