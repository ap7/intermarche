package com.intermarche.moninter.core

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency as defaultCurrency
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.computeInitialPrice
import com.intermarche.moninter.domain.product.discount
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.utils.CapacityFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withColor
import com.intermarche.moninter.utils.android.withStrikethrough
import com.intermarche.moninter.utils.countryLocale
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale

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
        "$label - $brand".toSpannable().apply {
            setSpan(
                StyleSpan(Typeface.BOLD),
                0,
                label.length + 2,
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
    product: Product?,
    isInCart: Boolean = false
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
            val witColorCondition: Boolean =
                if (isInCart) {
                    product?.benefits?.isNotEmpty() == true
                } else {
                    product?.benefits?.isNotEmpty() == true || product?.strikethroughPrice != null
                }
            if (witColorCondition) {
                withColor(resources.getColor(R.color.primary))
            }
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
                withColor(resources.getColor(R.color.primary))
            }
        }
    }
}

fun Product.toPricePerUnitLabel(locale: Locale, similarOffer: SimilarOffer? = null): String? {
    val label = priceUnitLabel ?: return null
    val pricePerUnit = similarOffer?.unitPrice ?: pricePerUnit
    return pricePerUnit?.let {
        "${PriceFormatter.format(locale = locale, price = it, currency = null)} $label"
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
    return if (inCart) {
        decorateDiscountPrice(locale, currency = currency, quantity = quantity, true)
    } else {
        strikethroughPrice?.let {
            PriceFormatter.format(locale, currency, it).toSpannable().withStrikethrough()
            decoratePriceBeforeDiscountForShopping(locale, currency, it)
        } ?: kotlin.run {
            decorateDiscountPrice(locale, currency = currency, quantity = quantity, false)
        }
    }
}
fun decoratePriceBeforeDiscountForShopping(
    locale: Locale,
    currency: Currency,
    strikethroughPrice: Double
): Spannable {
    return PriceFormatter.format(locale, currency, strikethroughPrice).toSpannable().withStrikethrough()
}

private fun Product.decorateDiscountPrice(
    locale: Locale,
    currency: Currency,
    quantity: Int,
    inCart: Boolean = false
): Spannable? {
    return discount?.let {
        val initialPrice = computeInitialPrice(quantity, inCart)
        if (initialPrice == 0.0) {
            null
        } else PriceFormatter.format(locale, currency, initialPrice).toSpannable()
            .withStrikethrough()
    }
}
const val NUMBER_OF_PICTO = 3
fun Product.pictosToQuickView(): List<String> {
    val result = mutableListOf<String>()
    if (CellProductRenderChooser.isProductCellRedesignEnabled) {
        result.addAll(pictograms.map { it.imageUrl }.filter { it.isNotBlank() }.take(NUMBER_OF_PICTO))
    } else {
        this.pictograms.firstOrNull {
            it.idCategory ==
                Product.Pictogram.CategoryType.QUALITY.id
        }?.let {
            result.add(it.imageUrl)
        }
        this.pictograms.firstOrNull {
            it.idCategory ==
                Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER.id
        }
            ?.let {
                result.add(it.imageUrl)
            }
    }

    return result.toList()
}
