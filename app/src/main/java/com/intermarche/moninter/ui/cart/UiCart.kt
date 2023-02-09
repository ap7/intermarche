package com.intermarche.moninter.ui.cart

import android.text.Spannable
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.CARD_BENEFIT
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.COLLECTOR
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.DISCOUNT
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.isNullOrEmpty
import java.util.Currency
import java.util.Locale

data class UiCartBenefits(
    val totalLoyaltyCardBenefit: String?,
    val totalDiscount: String?,
    val userHasLoyaltyCard: Boolean,
    val totalDiscountSource: Double? = 0.0,
    val collectors: List<Collector> = emptyList()
) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_benefits
}

fun mapBenefits(
    totalLoyaltyCardBenefit: Double?,
    totalDiscount: Double?,
    collectors: List<Collector>,
    userProfile: UserProfile
): UiCartBenefits? {
    val loyalty = if (userProfile.getAccount()?.isPro == true) null
    else totalLoyaltyCardBenefit

    return if (totalDiscount == null &&
        loyalty == null &&
        collectors.isNullOrEmpty()
    ) null else UiCartBenefits(
        totalLoyaltyCardBenefit = loyalty?.let {
            PriceFormatter.format(price = it, round = true)
        },
        totalDiscount = totalDiscount?.let {
            PriceFormatter.format(price = it, round = true)
        },
        userHasLoyaltyCard = userProfile.hasLoyaltyCard(),
        totalDiscountSource = totalDiscount,
        collectors = collectors
    )
}

data class BenefitItemView(
    val benefitType: BenefitType = CARD_BENEFIT,
    val value: String? = null,
    val libelle: String? = null,
    val picto: Int? = null,
    val collectorPictoUrl: String? = null,
    val isCardEnabled: Boolean = true,
    val isInfoAvailable: Boolean = false
) : MixedDelegate.Item {

    override val viewType = R.id.type_shopping_cart_benefits

    enum class BenefitType {
        CARD_BENEFIT,
        DISCOUNT,
        COLLECTOR
    }
}

class UiConflictCartItem(
    val cartItem: Item,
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
    val isAvailable: Boolean,
    typeConflict: ConflictItemType,
    isHeaderView: Boolean
) : UiConflictCartHeaderItem(typeConflict, isHeaderView) {
    override val viewType = R.id.type_shopping_cart_item
}

open class UiConflictCartHeaderItem(
    val typeConflict: ConflictItemType,
    val isHeaderView: Boolean
) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_item
}

enum class ConflictItemType(val readOnly: Boolean) {
    NO_STOCK(false),
    UNAVAILABLE(false),
    INVALID_ADVANTAGE(true),
    STOCK_CHANGED(true)
}

fun BenefitItemView.toValueColorRes() = when (this.benefitType) {
    CARD_BENEFIT -> if (this.isCardEnabled) R.color.loyalty_color else R.color.grey400
    DISCOUNT -> R.color.primary
    COLLECTOR -> R.color.text_strong
}

fun BenefitItemView.toLibelleColorRes() = when (this.benefitType) {
    CARD_BENEFIT -> if (this.isCardEnabled) R.color.default_text_color else R.color.grey400
    DISCOUNT, COLLECTOR -> R.color.default_text_color
}

fun BenefitItemView.toValueFormat() = when (this.benefitType) {
    CARD_BENEFIT, DISCOUNT -> this.value
    COLLECTOR -> "+${this.value}"
}

fun BenefitItemView.pictoTint() = when (this.benefitType) {
    CARD_BENEFIT -> if (this.isCardEnabled) R.color.loyalty_color else R.color.grey400
    DISCOUNT -> R.color.primary
    COLLECTOR -> R.color.transparent
}

fun BenefitItemView.collectorImageVisibility() = this.collectorPictoUrl?.let {
    when (this.benefitType) {
        CARD_BENEFIT, DISCOUNT -> false
        COLLECTOR -> true
    }
} ?: false

data class UiSubstitution(val userAcceptsGlobalSubstitution: Boolean) : MixedDelegate.Item {
    override val viewType = R.id.type_shopping_cart_substitution
}

/* ***************** */
/*      Mapping      */
/* ***************** */

fun ShoppingCart.Item.decoratePrice(
    resources: AndroidResources,
    locale: Locale,
    currency: Currency
): Spannable {
    product.marketPlace?.offerId = offerId
    return decoratePrice(price, locale, currency, resources, product, isInCart = true)
}

fun ShoppingCart.Item.decoratePriceBeforeDiscount(locale: Locale, currency: Currency): Spannable? {
    return product.decoratePriceBeforeDiscount(locale, currency, quantityIncrementCount, true)
}

fun Item.toUiConflictCartItem(
    type: ConflictItemType,
    isHeader: Boolean,
    locale: Locale,
    currency: Currency,
    resources: AndroidResources,
    isAvailable: Boolean = product.isAvailable
) = UiConflictCartItem(
    cartItem = this,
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
    isAvailable = isAvailable, // don't have Stock
    typeConflict = type,
    isHeaderView = isHeader
)
