package com.intermarche.moninter.ui.cart

import android.text.Spannable
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartModel
import com.intermarche.moninter.domain.cart.substitutables
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Currency
import java.util.Locale
import com.intermarche.moninter.core.currency as defaultCurrency


data class UiCart(val price: String,
                  val itemCount: String,
                  val items: Collection<UiCartItem>,
                  val benefits: UiBenefits?,
                  val uiSubstitution: UiSubstitution?)

data class UiCartItem(val cartItem: Item,
                      val id: String,
                      val description: CharSequence,
                      val conditioning: String,
                      val imageUrl: String?,
                      val quantity: String,
                      val productPrice: String,
                      val totalPrice: Spannable,
                      val totalInitialPrice: Spannable?,
                      val volume: String?,
                      val benefit: UiBenefit?,
                      val collector: UiCollector?,
                      val isAvailable: Boolean) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_item
}

data class UiCollector(val label: String,
                       val url: String,
                       val pointNbr: String
)

data class UiBenefits(val totalLoyaltyCardBenefit: String?,
                      val totalDiscount: String?,
                      val userHasLoyaltyCard: Boolean) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_benefits
}

data class UiSubstitution(val isAccepted: Boolean, val substitutableCount: Int) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_substitution
}


/* ***************** */
/*      Mapping      */
/* ***************** */

fun ShoppingCartModel.toUiCart(locale: Locale,
                               currency: Currency,
                               resources: AndroidResources,
                               userHasLoyaltyCard: Boolean,
                               acceptsSubstitution: Boolean,
                               isUserSignedIn: Boolean) = UiCart(price = PriceFormatter.format(locale, currency, price),
                                                                 itemCount = resources.getPluralString(R.plurals.shopping_cart_item_count, itemCount, itemCount),
                                                                 items = products.map { it.toUiCartItem(locale, currency, resources) },
                                                                 benefits = toUiBenefits(locale, currency, userHasLoyaltyCard),
                                                                 uiSubstitution = if (isUserSignedIn) UiSubstitution(acceptsSubstitution,
                                                                                                                     products.substitutables.count { it.acceptsSubstitution }
                                                                 ) else null)


fun ShoppingCartModel.toUiBenefits(locale: Locale,
                                   currency: Currency,
                                   userHasLoyalTyCard: Boolean) = if (totalDiscount == null && totalLoyaltyCardBenefit == null) null
else UiBenefits(totalLoyaltyCardBenefit = totalLoyaltyCardBenefit?.let { PriceFormatter.format(locale, currency, it, round = true) },
                totalDiscount = totalDiscount?.let { PriceFormatter.format(locale, currency, it, round = true) },
                userHasLoyaltyCard = userHasLoyalTyCard)

fun Item.toUiCartItem(locale: Locale,
                      currency: Currency,
                      resources: AndroidResources,
                      isAvailable: Boolean = product.isAvailable) = UiCartItem(cartItem = this,
                                                                               id = product.ean13,
                                                                               description = product.decorateLabel,
                                                                               conditioning = product.conditioning,
                                                                               imageUrl = product.imageUrl,
                                                                               quantity = getQuantityLabel(locale),
                                                                               productPrice = product.toPricePerUnitLabel(locale),
                                                                               totalPrice = decoratePrice(resources, locale, currency),
                                                                               totalInitialPrice = decoratePriceBeforeDiscount(locale, currency),
                                                                               volume = product.toVolumeLabel(locale),
                                                                               benefit = product.benefit?.toUiBenefit(resources, locale, currency),
                                                                               isAvailable = isAvailable, //don't have Stock
                                                                               collector = product.collector?.toUiCollector(resources)
)

private fun Product.Collector.toUiCollector(resources: AndroidResources): UiCollector? {
    return UiCollector(collectorLabel, collectorIcon, resources.getString(R.string.search_product_collector_count, collectorPoint))
}

fun ShoppingCart.Item.decoratePrice(resources: AndroidResources, locale: Locale, currency: Currency): Spannable {
    return decoratePrice(price, locale, currency, resources, product)
}

fun ShoppingCart.Item.decoratePriceBeforeDiscount(locale: Locale, currency: Currency): Spannable? {
    return product.decoratePriceBeforeDiscount(locale, currency, quantityIncrementCount)
}
