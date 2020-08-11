package com.intermarche.moninter.core

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.utils.QuantityFormatter
import java.util.Locale
import kotlin.math.roundToInt

fun ShoppingCart.Item.getQuantityLabel(locale: Locale = Locale.getDefault()): String = quantityLabel(product, quantityIncrementCount, locale)

internal fun quantityLabel(product: Product, quantityIncrementCount: Int, locale: Locale): String {
    return product.let {
        it.formatQuantity(it.getQuantity(quantityIncrementCount), locale)
    }
}

fun Product.formatQuantity(quantity: Int, locale: Locale = Locale.getDefault()): String = formatQuantity(quantity, type, locale)

fun Product.formatQuantityWithUnitWeight(quantity: Int, locale: Locale = Locale.getDefault()): String {
    val formattedQuantity = formatQuantity(quantity, type, locale)
    return weightUnit?.let { weightUnit ->
        val units = (quantity.toDouble() / weightUnit).roundToInt()
        libelleGrammage?.let { libelle ->
            "$formattedQuantity\n($units $libelle)"
        } ?: formattedQuantity
    } ?: formattedQuantity
}

fun formatQuantity(quantity: Int,
                   type: Product.ProductType?,
                   locale: Locale = Locale.getDefault()): String = when (type) {
    PVI -> QuantityFormatter.format(locale, quantity, 1000, type.toMeasureUnit())
    PPV, PUV, PUP, PU, null -> quantity.toString()

}