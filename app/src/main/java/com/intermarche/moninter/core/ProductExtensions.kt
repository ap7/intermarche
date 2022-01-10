package com.intermarche.moninter.core

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency as defaultCurrency
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.computeInitialPrice
import com.intermarche.moninter.domain.product.discount
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.CapacityFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withColor
import com.intermarche.moninter.utils.android.withStrikethrough
import com.intermarche.moninter.utils.countryLocale
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale

private const val NBR_PICTO_SHOWN = 3
val Product.measureUnit: String?
    get() = type?.toMeasureUnit()

fun Product.ProductType.toMeasureUnit(): String? = when (this) {
    Product.ProductType.PU -> null
    Product.ProductType.PVI, Product.ProductType.PUP, Product.ProductType.PPV -> "g"
    Product.ProductType.PUV -> "ml"
}

val Product.decorateLabel: CharSequence
    get() = decorateLabel(label, brand)

internal fun decorateLabel(label: String, brand: String?): CharSequence {
    return if (brand.isNullOrBlank()) {
        label
    } else {
        "$brand - $label".toSpannable().apply {
            setSpan(
                StyleSpan(Typeface.BOLD),
                0,
                brand.length + 2,
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
            )
        }
    }
}

fun Product.decoratePrice(
    resources: AndroidResources,
    locale: Locale,
    currency: Currency = defaultCurrency
): Spannable {
    return decoratePrice(price, locale, currency, resources, this)
}

fun decoratePrice(
    price: Double,
    locale: Locale,
    currency: Currency = defaultCurrency,
    resources: AndroidResources,
    product: Product?
): Spannable {
    return PriceFormatter.format(locale, currency, price).let {
        val floatIndex = it.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
        SpannableStringBuilder(it).apply {
            setSpan(
                RelativeSizeSpan(resources.getFloat(R.dimen.price_proportion)),
                0,
                if (floatIndex != -1) floatIndex else 0,
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
            )
            product?.benefit?.let { withColor(resources.getColor(R.color.red500)) }
        }
    }
}

fun decoratePriceMkp(
    price: Double,
    locale: Locale,
    currency: Currency = defaultCurrency,
    resources: AndroidResources,
    hasDiscount: Boolean
): Spannable {
    return PriceFormatter.format(locale, currency, price).let {
        val floatIndex = it.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
        SpannableStringBuilder(it).apply {
            setSpan(
                RelativeSizeSpan(resources.getFloat(R.dimen.price_proportion)),
                0,
                if (floatIndex != -1) floatIndex else 0,
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
            )
            if (hasDiscount) {
                withColor(resources.getColor(R.color.red500))
            }
        }
    }
}

fun decorateDiscountTwoShoppingCart(
    price: Double,
    locale: Locale,
    currency: Currency = defaultCurrency,
    resources: AndroidResources
): Spannable {
    return PriceFormatter.format(locale, currency, price).let {
        val floatIndex = it.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
        SpannableStringBuilder(it).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, it.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            append(" ")
            append(resources.getString(R.string.benifets_two_cart))
        }
    }
}

fun decorateTotalCartPrice(
    price: Double?,
    locale: Locale,
    currency: Currency = com.intermarche.moninter.core.currency,
    pricePorpotion: Float
): Spannable? {
    return price?.let {
        PriceFormatter.format(locale, currency, it).let {
            val floatIndex = it.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
            SpannableStringBuilder(it).apply {
                setSpan(
                    RelativeSizeSpan(pricePorpotion),
                    0,
                    if (floatIndex != -1) floatIndex else 0,
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                )
            }
        }
    }
}

fun Product.toPricePerUnitLabel(locale: Locale): String? {
    return pricePerUnit?.let { price ->
        priceUnitLabel?.let { label ->
            "${PriceFormatter.format(locale = locale, price = price, currency = null)} $label"
        }
    }
}

fun Product.toVolumeLabel(locale: Locale = countryLocale): String? {
    return if (type != Product.ProductType.PU && volume != 0) {
        CapacityFormatter.formatCapacity(
            locale,
            volume,
            1000,
            if (type == Product.ProductType.PUV) "ml" else "g",
            if (type == Product.ProductType.PUV) "l" else "kg"
        )
    } else {
        null
    }
}

fun Product.decoratePriceBeforeDiscount(
    locale: Locale,
    currency: Currency,
    quantity: Int,
    inCart: Boolean = false
): Spannable? {
    return strikethroughPrice?.let {
        PriceFormatter.format(locale, currency, it).toSpannable().withStrikethrough()
    } ?: kotlin.run {
        return discount?.let {
            val initialPrice = computeInitialPrice(quantity, inCart)
            if (initialPrice == 0.0) {
                null
            } else PriceFormatter.format(locale, currency, initialPrice).toSpannable()
                .withStrikethrough()
        }
    }
}

fun Product.pictosToQuickView(): List<Product.Pictogram> =
    pictograms.filter { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }
        .take(NBR_PICTO_SHOWN) // Can display Only 3 images (layout
