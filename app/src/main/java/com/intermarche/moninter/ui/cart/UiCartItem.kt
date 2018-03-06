package com.intermarche.moninter.ui.cart

import android.text.Spannable
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import java.util.Currency
import java.util.Locale
import com.intermarche.moninter.core.currency as defaultCurrency

data class UiCartItem(val cartItem: Item,
                      private val locale: Locale,
                      private val currency: Currency,
                      private val resources: AndroidResources,
                      val isAvailable: Boolean = cartItem.product.isAvailable) : MixedDelegate.Item {

    override val viewType = R.id.type_shopping_cart_item

    val id = cartItem.product.ean13

    val description = cartItem.product.decorateLabel

    val conditioning = cartItem.product.conditioning

    val imageUrl = cartItem.product.imageUrl

    val quantity = cartItem.getQuantityLabel(locale)

    val productPrice: String = cartItem.product.toPricePerUnitLabel(locale)

    val totalPrice = cartItem.decoratePrice(resources, locale, currency)

    val totalInitialPrice: Spannable? = cartItem.decoratePriceBeforeDiscount(locale, currency)

    val volume = cartItem.product.toVolumeLabel(locale)

    val benefit: UiBenefit? = cartItem.product.benefit?.toUiBenefit(resources, locale, currency)
}

fun ShoppingCart.Item.decoratePrice(resources: AndroidResources, locale: Locale, currency: Currency): Spannable {
    return decoratePrice(price, locale, currency, resources, product)
}

fun ShoppingCart.Item.decoratePriceBeforeDiscount(locale: Locale, currency: Currency): Spannable? {
    return product.decoratePriceBeforeDiscount(locale, currency, quantityIncrementCount)
}
