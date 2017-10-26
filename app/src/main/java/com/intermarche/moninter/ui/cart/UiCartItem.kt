package com.intermarche.moninter.ui.cart

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.Product.ProductType.PU
import com.intermarche.moninter.domain.Product.ProductType.PUV
import com.intermarche.moninter.domain.ShoppingCart.Item
import com.intermarche.moninter.domain.isAvailable
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.CapacityFormatter
import com.intermarche.moninter.utils.PriceFormatter
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale

class UiCartItem(val item: Item,
                 locale: Locale,
                 currency: Currency,
                 val isAvailable: Boolean = item.product.isAvailable) : MixedDelegate.Item {

    override val viewType = R.id.type_shopping_cart_item

    val description = with(item.product) {
        SpannableStringBuilder(brand?.let { "$it - $label" } ?: label).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, brand?.let { it.length + 2 } ?: 0, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        }
    }

    val conditioning = item.product.conditioning

    val imageUrl = item.product.imageUrl

    val quantity = item.quantity

    val productPrice = item.product.measureUnitCalculated.let { "${PriceFormatter.format(locale, it.price)} ${it.label}" }

    val totalPrice = PriceFormatter.format(locale, currency, item.price).let {
        val floatIndex = it.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
        SpannableStringBuilder(it).apply {
            setSpan(RelativeSizeSpan(1.55f), 0, if (floatIndex != -1) floatIndex else 0, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        }
    }

    val volume: String? = with(item.product) {
        if (type != PU && volume != null && volume != 0) {
            CapacityFormatter.formatCapacity(locale,
                                             volume!!,
                                             1000,
                                             if (type == PUV) "ml" else "g",
                                             if (type == PUV) "l" else "kg")
        } else {
            null
        }
    }
}
