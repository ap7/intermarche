package com.intermarche.moninter.ui.search

import com.intermarche.moninter.data.Product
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
            items.add(Item(0, "0"))
            val max: Int
            var i = 0
            var footer: Item? = null
            if (product.stock != null && product.stock * product.quantityInterval < product.maxQuantity) {
                max = product.stock * product.quantityInterval
                if (product.stock >= 10) {
                    footer = Item(-1, footerQuantityString!!)
                }
            } else
                max = product.maxQuantity * product.quantityInterval

            (product.minQuantity..max step product.quantityInterval).mapTo(items) {
                i++
                when (product.type) {
                    PVI ->
                        Item(i, QuantityFormatter.formatQuantity(Locale.getDefault(), it,
                                                                 product.quantityInterval,
                                                                 product.measureUnitCalculated.ratio,
                                                                 product.measureUnit))
                    else ->
                        Item(i, "$it")
                }
            }
            footer?.let { items.add(it) }
            items
        }

    }

}