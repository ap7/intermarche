package com.intermarche.moninter.ui.cart

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.computeInitialPrice
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.product.discount
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.CapacityFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withColor
import com.intermarche.moninter.utils.android.withStrikethrough
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale

data class UiCartItem(val cartItem: Item,
                      private val locale: Locale,
                      private val currency: Currency,
                      private val resources: AndroidResources,
                      val isAvailable: Boolean = cartItem.product.isAvailable) : MixedDelegate.Item {

    override val viewType = R.id.type_shopping_cart_item

    val id = cartItem.product.ean13

    val description = with(cartItem.product) {
        SpannableStringBuilder(brand?.let { "$it - $label" } ?: label).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, brand?.let { it.length + 2 } ?: 0, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        }
    }

    val conditioning = cartItem.product.conditioning

    val imageUrl = cartItem.product.imageUrl

    val quantity = cartItem.getQuantityLabel(locale)

    val productPrice: String = if (cartItem.product.type == PUV) {
        PriceFormatter.format(locale, currency, cartItem.product.price)
    } else {
        cartItem.product.measureUnitCalculated.let { "${PriceFormatter.format(locale, it.price)} ${it.label}" }
    }

    val totalPrice = PriceFormatter.format(locale, currency, cartItem.price).let {
        val floatIndex = it.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
        SpannableStringBuilder(it).apply {
            setSpan(RelativeSizeSpan(1.55f), 0, if (floatIndex != -1) floatIndex else 0, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            withColor(resources.getColor(if (cartItem.product.benefit == null) R.color.black else R.color.intermarche_red))
        }
    }

    val totalInitialPrice: Spannable? = if (cartItem.product.discount == null) {
        null
    } else {
        PriceFormatter.format(locale, currency, cartItem.product.computeInitialPrice(cartItem.quantity)).toSpannable().withStrikethrough()
    }

    val volume: String? = with(cartItem.product) {
        if (type != PU && volume != 0) {
            CapacityFormatter.formatCapacity(locale,
                                             volume,
                                             1000,
                                             if (type == PUV) "ml" else "g",
                                             if (type == PUV) "l" else "kg")
        } else {
            null
        }
    }

    val benefit: UiBenefit? = cartItem.product.benefit?.toUiBenefit(resources, locale, currency)
}
