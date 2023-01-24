package com.intermarche.moninter.ui.product.productcell

import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.core.formatQuantity
import com.intermarche.moninter.core.getUnitsPerWeight
import com.intermarche.moninter.core.pictosToQuickView
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ui.product.getScoreColor
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.ui.shared.views.product.formattedStandardDeliveryDate
import com.intermarche.moninter.ui.shared.views.product.getDeliveryLabel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

class ProductCellViewModel(
    private val product: Product,
    private val quantity: Int,
    private val isConnected: Boolean,
    private val cartRendering: CellProductCartRendering = CellProductCartRendering.SHELF,
) {
    val itemId: String? = product.itemId

    private var listenerItem: ((CellProductActions, ShoppingCart.Item) -> Unit)? = null

    fun initListener(listenerItem: (CellProductActions, ShoppingCart.Item) -> Unit) {
        this.listenerItem = listenerItem
    }
    private val item: ShoppingCart.Item = ShoppingCart.Item(
        product = product,
        quantityIncrementCount = quantity,
        acceptsSubstitution = true,
        isSynced = false,
        price = product.price
    )

    val listener: (CellProductActions, CellProductUiState) -> Unit = { action, _ ->
        listenerItem?.invoke(action, item)
    }

    val overflowActions = arrayListOf<Pair<String, () -> Unit>>()

    val state: CellProductUiState

    init {
        with(product) {
            val pictos = pictosToQuickView()

            state = CellProductUiState(
                renderingMode = cartRendering,
                idProduit = idProduit,
                imageUrl = imageUrl,
                isAvailable = isAvailable,
                category = category,
                volumeLabel = toVolumeLabel(),
                scoreInnit = getScoreInnit(),
                scoreColor = getScoreInnit().getScoreColor()?.let { Color(it) },
                brand = brand,
                label = label,
                conditioning = conditioning,
                productOrigin = productOrigin.formatOrigin(),
                pictoUrl1 = pictos.getOrNull(0),
                pictoUrl2 = pictos.getOrNull(1),
                pictos = pictos,
                benefit = benefit,
                shoppingListAllowed = isShoppingListAllowed(),
                isMarketPlace = isMarketPlace,
                hasAlternatives = hasAlternatives ?: false,
                quantityLabel = buildQuantityLabel(),
                quantity = quantity,
                price = if (isAvailable) ProductPriceModel(
                    hasBenefit = hasBenefit,
                    price = buildPrice(),
                    strikeThroughPrice = buildStrikethroughPrice(),
                    pricePerUnit = toPricePerUnitLabel(countryLocale),
                    isPriceHighlighted = hasBenefit &&
                        !(benefit is LoyaltyCardBenefit || benefit is BundleDiscount)

                ) else null,
                customOffer = false,
                marketPlaceSeller = marketPlace?.seller?.name,
                marketPlaceDelivery = getDeliveryLabel(),
                marketPlaceDeliveryMinDays = formattedStandardDeliveryDate(),
                collector = collector,
                unitsPerWeight = getUnitsPerWeight(getQuantity(quantity)),
                hasComment = false,
                highlightBenefit = null,
                isAddToCartEnabled = true,
                showProspectusMention = false,
                isEverydayProductAtBestPrice = isEverydayProductAtBestPrice
            )
        }

        buildOverflowActions()
    }

    private fun buildQuantityLabel(): String {
        return formatQuantity(
            quantity = product.getQuantity(quantity),
            type = product.type
        )
    }

    private fun buildPrice(): String {
        return PriceFormatter.format(price = product.price)
    }

    private fun buildStrikethroughPrice(): String? {
        return product.strikethroughPrice?.let {
            PriceFormatter.format(price = it)
        }
    }

    private fun buildOverflowActions() {
        if (isShoppingListAllowed()) {
            overflowActions.add(
                0,
                getStringI18N(R.string.scan_history_add_list) to {
                    listenerItem?.invoke(CellProductActions.SHOPPING_LIST, item)
                }
            )
        }
    }

    private fun isShoppingListAllowed(): Boolean {
        return (
            !product.isMarketPlace &&
                product.idProduit.isNotBlank() &&
                isConnected
            )
    }
}
