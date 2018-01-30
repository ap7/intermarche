package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

data class ShoppingCartSummary(val price: Double, val itemCount: Int)

fun ShoppingCartSummary.toItemCountLabel(stringResource: StringResource): String = stringResource.getValue(R.plurals.shopping_cart_footer_item_count, itemCount, itemCount)
fun ShoppingCartSummary.toPriceLabel(locale: Locale = Locale.getDefault()): String = PriceFormatter.format(locale, currency, price)
fun ShoppingCartSummary.toUiShoppingCartSummary(stringResource: StringResource, locale: Locale = Locale.getDefault()) = UiCartFooter(toPriceLabel(locale), toItemCountLabel(stringResource))