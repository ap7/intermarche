package com.intermarche.moninter.ui.shared.dialog


import android.content.Context
import android.os.Parcelable
import com.intermarche.moninter.R
import com.intermarche.moninter.core.measureUnit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.utils.QuantityFormatter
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
        return populateItems(product, max, locale).apply { footer?.let { add(it) } }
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

    private fun computeMaxItemsAndFooterIfNecessary(upperLimitType: UpperLimitType,
                                                    product: Product): Pair<Int, Item?> = when (upperLimitType) {
        UpperLimitType.STOCK -> {
            Pair(product.stock * product.quantityInterval,
                 if (product.stock >= 10) footerItem(resources.getQuantityString(R.plurals.quantity_picker_insufficient_stock, product.stock, product.stock)) else null)
        }

        UpperLimitType.BENEFIT -> {
            val max = product.benefit?.maxAllowedProductCount!!
            Pair(max * product.quantityInterval,
                 footerItem(resources.getString(R.string.quantity_picker_benefit_max, max)))
        }

        UpperLimitType.MAX_ALLOWED -> {
            Pair(product.maxQuantity * product.quantityInterval,
                 null)
        }
    }

    private fun footerItem(text: String) = Item(-1, text)

    internal fun getUpperLimitType(product: Product): UpperLimitType = when {
        product.benefit?.maxAllowedProductCount.isLessThan(product.stock) -> UpperLimitType.BENEFIT
        product.stock < product.maxQuantity -> UpperLimitType.STOCK
        else -> UpperLimitType.MAX_ALLOWED
    }

    internal enum class UpperLimitType { STOCK, MAX_ALLOWED, BENEFIT }
}