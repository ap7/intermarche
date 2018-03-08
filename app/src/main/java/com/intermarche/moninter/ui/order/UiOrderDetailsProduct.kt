package com.intermarche.moninter.ui.order

import android.text.Spannable
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.quantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import java.util.Currency
import java.util.Locale
import com.intermarche.moninter.core.currency as defaultCurrency

data class UiOrderDetailsProduct(val imageUrl: String,
                                 val description: CharSequence,
                                 val totalPriceLabel: CharSequence,
                                 val totalInitialPriceLabel: CharSequence?,
                                 val quantityLabel: String,
                                 val product: Product?,
                                 val locale: Locale,
                                 val currency: Currency,
                                 val resources: AndroidResources) : MixedDelegate.Item {
    override val viewType = R.id.type_order_details_product_item

    val conditioning = product?.conditioning

    val productPrice: String? = product?.toPricePerUnitLabel(locale)

    val volume = product?.toVolumeLabel(locale)

    val benefit: UiBenefit? = product?.benefit?.toUiBenefit(resources, locale, currency)
}

fun OrderPlaced.Item.getQuantityLabel(locale: Locale): String = product?.let { quantityLabel(it, quantityIncrementCount, locale) }
        ?: quantityIncrementCount.toString()

val OrderPlaced.Item.decorateLabel: CharSequence
    get() = decorateLabel(label, brand)

fun OrderPlaced.Item.decorateTotalPrice(resources: AndroidResources, locale: Locale, currency: Currency): Spannable {
    return decoratePrice(product?.computePrice(quantityIncrementCount) ?: price, locale, currency, resources, product)
}

fun OrderPlaced.Item.decoratePriceBeforeDiscount(locale: Locale, currency: Currency): Spannable? {
    return product?.decoratePriceBeforeDiscount(locale, currency, quantityIncrementCount)
}
