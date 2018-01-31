package com.intermarche.moninter.ui.shared.dialog


import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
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

        companion object {
            val DeleteItem = Item(0, "")
        }
    }

    fun getItems(product: Product, footerQuantityString: String?, locale: Locale = Locale.getDefault()): List<Item> {
        return synchronized(this) {
            val (max, footer) = computeMaxItemsAndFooterIfNecessary(product, footerQuantityString)
            populateItems(product, max, locale).apply { footer?.let { add(it) } }
        }
    }

    private fun populateItems(product: Product, max: Int, locale: Locale): MutableList<Item> {
        val items: MutableList<Item> = mutableListOf()
        items.add(Item.DeleteItem)
        return (product.minQuantity..max step product.quantityInterval).mapIndexedTo(items) { i, quantity ->
            when (product.type) {
                PVI ->
                    Item(i + 1, QuantityFormatter.format(locale, quantity,
                                                         product.quantityInterval,
                                                         product.measureUnitCalculated.ratio,
                                                         product.measureUnit))
                else ->
                    Item(i + 1, "$quantity")
            }
        }
    }

    private fun computeMaxItemsAndFooterIfNecessary(product: Product, footerQuantityString: String?): Pair<Int, Item?> {
        val max: Int
        var footer: Item? = null
        if (product.stock != null && product.stock!! * product.quantityInterval < product.maxQuantity) {
            max = product.stock!! * product.quantityInterval
            if (product.stock!! >= 10) footer = Item(-1, footerQuantityString!!)
        } else
            max = product.maxQuantity * product.quantityInterval
        return max to footer
    }

}