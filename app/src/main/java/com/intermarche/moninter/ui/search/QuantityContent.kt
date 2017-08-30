package com.intermarche.moninter.ui.search

import com.intermarche.moninter.data.Product
import com.intermarche.moninter.data.Product.ProductType.PPV
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.data.Product.ProductType.PUV
import com.intermarche.moninter.data.Product.ProductType.PVI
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

    fun getItems(product: Product, footerQuantityString: String?): List<Item> {
        return synchronized(this) {
            val items: MutableList<Item> = mutableListOf()
            product.apply {
                items.add(Item(0, "0"))
                val max: Int
                var i = 0
                var footer: Item? = null
                when (type) {
                        PPV, PUV, PUP, PU -> {
                        if (stock != null && stock < maxQuantity) {
                            max = stock
                            if (stock >= 10) {
                                footer = Item(-1, footerQuantityString!!)
                            }
                        } else
                            max = maxQuantity
                        (minQuantity..max step quantityInterval).mapTo(items) {
                            i++
                            Item(i, "$it")
                        }
                    }
                    PVI -> {
                        if (stock != null && stock * quantityInterval < maxQuantity) {
                            max = stock * quantityInterval
                            if (stock >= 10) {
                                footer = Item(-1, footerQuantityString!!)
                            }
                        } else max = maxQuantity * quantityInterval

                        (minQuantity..max step quantityInterval).mapTo(items) {
                            i++
                            Item(i, QuantityFormatter.formatQuantity(Locale.getDefault(), it,
                                                                     quantityInterval,
                                                                     measureUnitCalculated.ratio,
                                                                     measureUnit))
                        }
                    }
                }
                footer?.let { items.add(it) }
            }
            items
        }

    }

}