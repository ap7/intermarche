package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import java.util.Locale

fun ShoppingCartSummary.toItemCountLabel(androidResources: AndroidResources): String =
    getItemsCountLabel(androidResources, itemCount)

fun getItemsCountLabel(androidResources: AndroidResources, itemsNumber: Int): String =
    when (itemsNumber) {
        0 -> androidResources.getString(R.string.shopping_cart_item_zero_count)
        else -> androidResources.getPluralString(
            R.plurals.shopping_cart_item_count,
            itemsNumber,
            itemsNumber
        )
    }

fun ShoppingCartSummary.toPriceLabel(locale: Locale = countryLocale): String =
    PriceFormatter.format(locale, currency, price)

fun ShoppingCartSummary.toUiShoppingCartSummary(
    androidResources: AndroidResources,
    locale: Locale = countryLocale
) = UiCartFooter(toPriceLabel(locale), toItemCountLabel(androidResources))
