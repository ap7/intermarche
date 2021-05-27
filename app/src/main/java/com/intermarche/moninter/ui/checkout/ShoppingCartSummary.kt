package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

fun ShoppingCartSummary.toItemCountLabel(androidResources: AndroidResources): String =
        when (itemCount) {
            0 -> androidResources.getString(R.string.shopping_cart_item_zero_count)
            else -> androidResources.getPluralString(R.plurals.shopping_cart_item_count, itemCount, itemCount)
        }

fun ShoppingCartSummary.toPriceLabel(locale: Locale = Locale.getDefault()): String = PriceFormatter.format(locale, currency, price)
fun ShoppingCartSummary.toUiShoppingCartSummary(androidResources: AndroidResources, locale: Locale = Locale.getDefault()) = UiCartFooter(toPriceLabel(locale), toItemCountLabel(androidResources))