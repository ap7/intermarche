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

fun ShoppingCart.Item.getQuantityLabel(locale: Locale = Locale.getDefault()): String = product.getQuantityLabel(product.getQuantity(quantityIncrementCount), locale)

fun Product.getQuantityLabel(quantity: Int, locale: Locale = Locale.getDefault()): String = computeQuantityLabel(this, quantity, locale)

fun computeQuantityLabel(product: Product, quantity: Int, locale: Locale = Locale.getDefault()): String = when (product.type) {
    PVI -> QuantityFormatter.format(locale,
                                    quantity,
                                    product.measureUnitCalculated.ratio,
                                    product.measureUnit)
    PPV, PUV, PUP, PU -> quantity.toString()
}

fun ShoppingCart.update(product: Product, quantity: Int) {
    if (quantity > 0) addOrUpdate(product, quantity) else delete(product)
}

