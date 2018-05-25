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

fun ShoppingCart.Item.getQuantityLabel(locale: Locale = Locale.getDefault()): String = quantityLabel(product, quantityIncrementCount, locale)

internal fun quantityLabel(product: Product, quantityIncrementCount: Int, locale: Locale): String {
    return product.let {
        it.formatQuantity(it.getQuantity(quantityIncrementCount), locale)
    }
}

fun Product.formatQuantity(quantity: Int, locale: Locale = Locale.getDefault()): String = formatQuantity(quantity, type, measureUnit, locale)

fun formatQuantity(quantity: Int,
                   type: Product.ProductType,
                   measureUnit: String?,
                   locale: Locale = Locale.getDefault()): String = when (type) {
    PVI -> QuantityFormatter.format(locale, quantity, 1000, measureUnit)
    PPV, PUV, PUP, PU -> quantity.toString()
}

fun ShoppingCart.update(product: Product, quantity: Int) {
    if (quantity > 0) addOrUpdate(product, quantity) else delete(product)
}