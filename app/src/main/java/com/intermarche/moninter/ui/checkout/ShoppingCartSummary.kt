package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

data class ShoppingCartSummary(val price: Double, val itemCount: Int)

fun ShoppingCartSummary.toItemCountLabel(androidResources: AndroidResources): String = androidResources.getPluralString(R.plurals.shopping_cart_footer_item_count, itemCount, itemCount)
fun ShoppingCartSummary.toPriceLabel(locale: Locale = Locale.getDefault()): String = PriceFormatter.format(locale, currency, price)
fun ShoppingCartSummary.toUiShoppingCartSummary(androidResources: AndroidResources, locale: Locale = Locale.getDefault()) = UiCartFooter(toPriceLabel(locale), toItemCountLabel(androidResources))