package com.intermarche.moninter.ui.shared.dialog


import android.content.Context
import android.os.Parcelable
import com.intermarche.moninter.R
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.utils.isLessThan
import kotlinx.android.parcel.Parcelize
import java.util.Locale

class QuantityContent(context: Context) {
    private val resources = context.resources

    @Parcelize
    class Item(val units: Int, val label: String) : Parcelable {

        override fun toString(): String {
            return label
        }

        companion object {
            val DeleteItem = Item(0, "")
        }
    }

    fun getItems(product: Product, locale: Locale = Locale.getDefault()): List<Item> {
        val (max, footer) = computeMaxItemsAndFooterIfNecessary(getUpperLimitType(product), product)
        return populateItems(product, max, locale).apply { footer?.let { add(it) } }.toList()
    }

    private fun populateItems(product: Product, max: Int, locale: Locale): MutableList<Item> {
        val items: MutableList<Item> = mutableListOf()
        items.add(Item.DeleteItem)
        return (product.firstQuantityIncrement..product.getQuantity(max) step product.quantityIncrement).mapIndexedTo(items) { index, quantity ->
            Item(index + 1,
                 product.getQuantityLabel(quantity, locale))
        }
    }

    private fun computeMaxItemsAndFooterIfNecessary(upperLimitType: UpperLimitType,
                                                    product: Product): Pair<Int, Item?> = when (upperLimitType) {
        UpperLimitType.STOCK -> {
            Pair(product.stock,
                 if (product.stock >= 10) footerItem(resources.getQuantityString(R.plurals.quantity_picker_insufficient_stock, product.stock, product.stock)) else null)
        }

        UpperLimitType.BENEFIT -> {
            val max = product.benefit?.maxAllowedProductCount!!
            Pair(max,
                 footerItem(resources.getString(R.string.quantity_picker_benefit_max, max)))
        }

        UpperLimitType.MAX_ALLOWED -> {
            Pair(product.maxQuantityIncrementCount,
                 null)
        }
    }

    private fun footerItem(text: String) = Item(-1, text)

    internal fun getUpperLimitType(product: Product): UpperLimitType = when {
        product.benefit?.maxAllowedProductCount.isLessThan(product.stock) -> UpperLimitType.BENEFIT
        product.stock < product.maxQuantityIncrementCount -> UpperLimitType.STOCK
        else -> UpperLimitType.MAX_ALLOWED
    }

    internal enum class UpperLimitType { STOCK, MAX_ALLOWED, BENEFIT }
}