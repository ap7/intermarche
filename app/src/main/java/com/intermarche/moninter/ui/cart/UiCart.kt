package com.intermarche.moninter.ui.cart

import android.os.Parcelable
import android.text.Spannable
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.substitutables
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.getBenefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.CARD_BENEFIT
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.COLLECTOR
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.DISCOUNT
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.chooseImportantPictoAsViewModel
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.ui.shared.views.product.getDeliveryLabel
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.PriceFormatter
import kotlinx.android.parcel.Parcelize
import java.util.Currency
import java.util.Locale


data class UiCartV2(val sellerName : String, val totalPrice: Double,
                    val totalEconomies: Double,
                    val totalCount: String,
                    val items: Collection<UiCartItem>,
                    val uiSubstitution: UiSubstitution?)

data class UiCart(val price: String,
                  val itemCount: String,
                  val items: Collection<UiCartItem>,
                  val uiSubstitution: UiSubstitution?)


data class UiCartItem(val cartItem: Item,
                      val id: String,
                      val description: CharSequence,
                      val conditioning: String?,
                      val imageUrl: String?,
                      val quantity: String,
                      val productPrice: String?,
                      val totalPrice: Spannable,
                      val totalInitialPrice: Spannable?,
                      val volume: String?,
                      val productOrigin: String?,
                      val benefit: UiBenefit?,
                      val importantPicto: ImportantPictoViewModel?,
                      val isAvailable: Boolean,
                      val marketPlaceSeller: String?,
                      val marketPlaceDelivery: String?,
                      val productCategory: String?=null) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_item
}

@Parcelize
data class UiCartBenefits(val totalLoyaltyCardBenefit: String?,
                          val totalDiscount: String?,
                          val userHasLoyaltyCard: Boolean,
                          val totalDiscountSource: Double? = 0.0,
                          val collectors: List<Collector> = emptyList()) : MixedDelegate.Item, Parcelable {
    override val viewType = R.id.type_shopping_cart_benefits
}

data class BenefitItemView(val benefitType: BenefitType = CARD_BENEFIT,
                           val value: String? = null,
                           val libelle: String? = null,
                           val picto: Int? = null,
                           val collectorPictoUrl: String? = null,
                           val isCardEnabled: Boolean = true) : MixedDelegate.Item {

    override val viewType = R.id.type_shopping_cart_benefits

    enum class BenefitType {
        CARD_BENEFIT,
        DISCOUNT,
        COLLECTOR
    }
}


class UiConflictCartItem(val cartItem: Item,
                         val id: String,
                         val description: CharSequence,
                         val conditioning: String?,
                         val imageUrl: String?,
                         var quantity: String,
                         val productPrice: String?,
                         val totalPrice: Spannable,
                         val volume: String?,
                         val productOrigin: String?,
                         val benefit: UiBenefit?,
                         val isAvailable: Boolean, typeConflict: ConflictItemType, isHeaderView: Boolean) : UiConflictCartHeaderItem(typeConflict, isHeaderView) {
    override val viewType = R.id.type_shopping_cart_item
}

open class UiConflictCartHeaderItem(
        val typeConflict: ConflictItemType,
        val isHeaderView: Boolean) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_item
}


enum class ConflictItemType(val readOnly:Boolean) {
    NO_STOCK(false),
    UNAVAILABLE(false),
    INVALID_ADVANTAGE(true),
    STOCK_CHANGED(true)
}


fun BenefitItemView.toValueColorRes() = when (this.benefitType) {
    CARD_BENEFIT -> if (this.isCardEnabled) R.color.shopping_cart_benefit_loyalty else R.color.grey_shade
    DISCOUNT -> R.color.shopping_cart_benefit_discount
    COLLECTOR -> R.color.text_strong
}

fun BenefitItemView.toLibelleColorRes() = when (this.benefitType) {
    CARD_BENEFIT -> if (this.isCardEnabled) R.color.black else R.color.grey_shade
    DISCOUNT, COLLECTOR -> R.color.black
}

fun BenefitItemView.toValueFormat() = when (this.benefitType) {
    CARD_BENEFIT, DISCOUNT -> this.value
    COLLECTOR -> "+${this.value}"
}

fun BenefitItemView.pictoTint() = when (this.benefitType) {
    CARD_BENEFIT -> if (this.isCardEnabled) R.color.shopping_cart_benefit_loyalty else R.color.grey_shade
    DISCOUNT -> R.color.shopping_cart_benefit_discount
    COLLECTOR -> R.color.transparent
}

fun BenefitItemView.collectorImageVisibility() = this.collectorPictoUrl?.let {
    when (this.benefitType) {
        CARD_BENEFIT, DISCOUNT -> false
        COLLECTOR -> true
    }
} ?: false

data class UiSubstitution(val hasASubstitutableItem: Boolean, val numberOfChosenItems: Int, val containsAvailableItems: Boolean = false) : MixedDelegate.Item {
    val isAvailable = numberOfChosenItems > 0
    override val viewType = R.id.type_shopping_cart_substitution
}


/* ***************** */
/*      Mapping      */
/* ***************** */

fun Collection<Item>.toUiCart(locale: Locale,
                              currency: Currency,
                              resources: AndroidResources,
                              totalPrice: Double,
                              isUserSignedIn: Boolean): UiCart {
    val hasASubstitutableItem = this.substitutables.count() > 0
    val numberOfChosenItems = this.substitutables.count { it.acceptsSubstitution }
    val containsAvailableItems = this.any { it.product.isAvailable }
    val uiSubstitution = if (isUserSignedIn) UiSubstitution(hasASubstitutableItem,
                                                            numberOfChosenItems,
                                                            containsAvailableItems
    ) else null
    val sizeUnavailableItems = this.filter {
        !it.product.isAvailable
    }.size
    val countItem = if ((size - sizeUnavailableItems) < 0) 0 else size - sizeUnavailableItems
    return UiCart(price = PriceFormatter.format(locale, currency, totalPrice),
                  itemCount = resources.getPluralString(R.plurals.shopping_cart_item_count, countItem, countItem),
                  items = map { it.toUiCartItem(locale, currency, resources) },
                  uiSubstitution = uiSubstitution)
}

fun Collection<Item>.toUiCartV2(sellerName: String, locale: Locale,
                                currency: Currency,
                                resources: AndroidResources,
                                economies : Double,
                                totalPrice: Double,
                                isUserSignedIn: Boolean): UiCartV2 {
    val hasASubstitutableItem = this.substitutables.count() > 0
    val numberOfChosenItems = this.substitutables.count { it.acceptsSubstitution }
    val containsAvailableItems = this.any { it.product.isAvailable }
    val uiSubstitution = if (isUserSignedIn) UiSubstitution(hasASubstitutableItem,
                                                            numberOfChosenItems,
                                                            containsAvailableItems
    ) else null
    val sizeUnavailableItems = this.filter {
        !it.product.isAvailable
    }.size
    val countItem = if ((size - sizeUnavailableItems) < 0) 0 else size - sizeUnavailableItems
    return UiCartV2(sellerName,
                    totalPrice,
                    economies,
                    totalCount = resources.getPluralString(R.plurals.shopping_cart_item_count, countItem, countItem),
                    items = map { it.toUiCartItem(locale, currency, resources) },
                    uiSubstitution = uiSubstitution)
}

fun PreOrderStatus.toUiCartBenefits(locale: Locale,
                                    currency: Currency,
                                    userHasLoyalTyCard: Boolean) = if (totalDiscount == null && totalLoyaltyBenefit == null && collectors.isNullOrEmpty()) null
else UiCartBenefits(totalLoyaltyCardBenefit = totalLoyaltyBenefit?.let { PriceFormatter.format(locale, currency, it, round = true) },
                    totalDiscount = totalDiscount?.let { PriceFormatter.format(locale, currency, it, round = true) },
                    userHasLoyaltyCard = userHasLoyalTyCard,
                    totalDiscountSource =  totalDiscount,
                    collectors = collectors)

fun Item.toUiCartItem(locale: Locale,
                      currency: Currency,
                      resources: AndroidResources,
                      isAvailable: Boolean = product.isAvailable) = UiCartItem(cartItem = this,
                                                                               id = product.idProduit,
                                                                               description = product.decorateLabel,
                                                                               conditioning = product.conditioning,
                                                                               imageUrl = product.imageUrl,
                                                                               quantity = getQuantityLabel(locale),
                                                                               productPrice = product.toPricePerUnitLabel(locale),
                                                                               totalPrice = decoratePrice(resources, locale, currency),
                                                                               totalInitialPrice = decoratePriceBeforeDiscount(locale, currency),
                                                                               volume = product.toVolumeLabel(locale),
                                                                               productOrigin = product.productOrigin?.formatOrigin()?:"",
                                                                               benefit = getBenefit()?.toUiBenefit(resources, locale, currency),
                                                                               isAvailable = isAvailable, //don't have Stock
                                                                               importantPicto = product.chooseImportantPictoAsViewModel(),
                                                                               productCategory = product.category,
                                                                               marketPlaceSeller = if (product.isMarketPlace) {
                                                                                   product.marketPlace?.offers?.firstOrNull { it.offerId == offerId }?.seller?.name
                                                                                           ?: kotlin.run {
                                                                                               product.marketPlace?.seller?.name
                                                                                           }
                                                                               } else null,
                                                                               marketPlaceDelivery = product.getDeliveryLabel(resources, offerId)
)


fun ShoppingCart.Item.decoratePrice(resources: AndroidResources, locale: Locale, currency: Currency): Spannable {
    product.marketPlace?.offerId = offerId
    return decoratePrice(price, locale, currency, resources, product)
}

fun ShoppingCart.Item.decoratePriceBeforeDiscount(locale: Locale, currency: Currency): Spannable? {
    return product.decoratePriceBeforeDiscount(locale, currency, quantityIncrementCount, true)
}

fun Item.toUiConflictCartItem(type: ConflictItemType,
                              isHeader: Boolean,
                              locale: Locale,
                              currency: Currency,
                              resources: AndroidResources,
                              isAvailable: Boolean = product.isAvailable) = UiConflictCartItem(cartItem = this,
                                                                                               id = product.idProduit,
                                                                                               description = product.decorateLabel,
                                                                                               conditioning = product.conditioning,
                                                                                               imageUrl = product.imageUrl,
                                                                                               quantity = getQuantityLabel(locale),
                                                                                               productPrice = product.toPricePerUnitLabel(locale),
                                                                                               totalPrice = decoratePrice(resources, locale, currency),
                                                                                               volume = product.toVolumeLabel(locale),
                                                                                               productOrigin = product.productOrigin.formatOrigin(),
                                                                                               benefit = product.benefit?.toUiBenefit(resources, locale, currency),
                                                                                               isAvailable = isAvailable, //don't have Stock
                                                                                               typeConflict = type,
                                                                                               isHeaderView = isHeader
)


