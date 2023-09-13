package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.getQuantityLabel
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
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.cart.decoratePriceBeforeDiscount
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.getScoreColor
import com.intermarche.moninter.ui.product.productcell.CellProductActions.COMMENT
import com.intermarche.moninter.ui.product.productcell.CellProductActions.DELETE
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering.CART
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering.QUADRIPTIQUE_SLIDER
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.ui.shared.views.product.getDeliveryLabel
import com.intermarche.moninter.ui.shared.views.product.getDeliveryMinDays
import com.intermarche.moninter.utils.ComposePackagePrivate
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun CellProduct(
    cellModel: CellProductModel,
    shoppingListAllowed: Boolean,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
    cartRendering: CellProductCartRendering = CellProductCartRendering.SHELF,
    customOffer: Boolean = false,
    isAddToCartEnabled: Boolean = true,
    showProspectusMention: Boolean = false,
    cellProductModifier: Modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight(),
) {
    MonInterTheme {
        val overflowActions = arrayListOf<Pair<String, () -> Unit>>()
        if (!cellModel.product.isMarketPlace && shoppingListAllowed) {
            overflowActions.add(
                0,
                Pair(
                    stringResource(id = R.string.scan_history_add_list),
                ) { listener.invoke(CellProductActions.SHOPPING_LIST, cellModel) },
            )
        }
        overflowActions.addAll(listActionsOverflow)
        val state = cellModel.toCellProductUiState(
            cartRendering = cartRendering,
            customOffer = customOffer,
            isAddToCartEnabled = isAddToCartEnabled,
            showProspectusMention = showProspectusMention,
            shoppingListAllowed = shoppingListAllowed,
        )
        if (cartRendering == CellProductCartRendering.SLIDER ||
            cartRendering == QUADRIPTIQUE_SLIDER
        ) {
            CellProductSlider(
                state = state,
                listener = { action, _ -> listener(action, cellModel) },
                listActionsOverflow = overflowActions,
            )
        } else {
            CellProduct(
                modifier = cellProductModifier,
                state = state,
            ) { action, _ -> listener(action, cellModel) }
        }
    }
}

@OptIn(ComposePackagePrivate::class)
@Composable
fun CartCellProduct(
    item: ShoppingCart.Item,
    listener: (CellProductActions, ShoppingCart.Item) -> Unit,
    modifier: Modifier = Modifier,
) {
    MonInterTheme {
        CartCellProduct(
            state = item.product.toCellProductUiState(
                cartRendering = CART,
                quantityLabel = item.getQuantityLabel(),
                quantity = item.quantityIncrementCount,
                strikeThroughPrice = item
                    .decoratePriceBeforeDiscount(countryLocale, currency)?.toString(),
                price = PriceFormatter.itmPriceFormat(price = item.price),
                hasComment = !item.comment.isNullOrBlank(),
                // isUserConnected: Boolean = false,
                // customOffer: Boolean = false
            ),
            listener = { action, _ -> listener(action, item) },
            listActionsOverflow = arrayListOf(
                stringResource(string.add_comment_to_picker)
                    to { listener(COMMENT, item) },
                stringResource(string.remove_cart_item)
                    to { listener(DELETE, item) },
            ),
            modifier = modifier,
        )
    }
}

@OptIn(ComposePackagePrivate::class)
@Composable
fun CellProductReadOnly(
    item: ShoppingCart.Item,
    cartRendering: CellProductCartRendering = CellProductCartRendering.CUMBERSOME,
) {
    MonInterTheme {
        CartCellProduct(
            state = item.product.toCellProductUiState(
                cartRendering = cartRendering,
                quantityLabel = item.getQuantityLabel(countryLocale),
                quantity = item.quantityIncrementCount,
                strikeThroughPrice = item.decoratePriceBeforeDiscount(countryLocale, currency)
                    ?.toString(),
                price = PriceFormatter.itmPriceFormat(price = item.price),
            ),
            listener = { _, _ -> },
        )
    }
}

fun Product.toCellProductUiState(
    cartRendering: CellProductCartRendering,
    quantityLabel: String,
    quantity: Int,
    strikeThroughPrice: String?,
    price: String,
    shoppingListAllowed: Boolean = false,
    customOffer: Boolean = false,
    hasComment: Boolean = false,
    highlightBenefit: HighlightBenefit? = null,
    isAddToCartEnabled: Boolean = true,
    showProspectusMention: Boolean = false,
): CellProductUiState {
    val pictos = pictosToQuickView()
    return CellProductUiState(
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
        customBanner = customBanner,
        benefit = benefit,
        shoppingListAllowed = shoppingListAllowed && !isMarketPlace,
        isMarketPlace = isMarketPlace,
        hasAlternatives = hasAlternatives ?: false,
        quantityLabel = quantityLabel,
        quantity = quantity,
        price = if (isAvailable || showProspectusMention) {
            ProductPriceModel(
                hasBenefit = hasBenefit,
                price = price,
                strikeThroughPrice = strikeThroughPrice,
                pricePerUnit = toPricePerUnitLabel(countryLocale),
                isPriceHighlighted = (
                    (hasBenefit && !(benefit is LoyaltyCardBenefit || benefit is BundleDiscount)) ||
                        (cartRendering != CART && strikeThroughPrice != null)
                    ),
            )
        } else {
            null
        },
        customOffer = customOffer,
        marketPlaceSeller = marketPlace?.seller?.name,
        marketPlaceDelivery = getDeliveryLabel(),
        marketPlaceDeliveryMinDays = getDeliveryMinDays(),
        marketPlaceStateProduct = marketPlace?.state,
        collector = collector,
        unitsPerWeight = getUnitsPerWeight(getQuantity(quantity)),
        hasComment = hasComment,
        highlightBenefit = highlightBenefit,
        isAddToCartEnabled = isAddToCartEnabled,
        showProspectusMention = showProspectusMention,
        isSponsored = isSponsored,
        isSimilarProductAllowed = isAddToCartEnabled && marketPlace == null &&
            FeatureFlippingConfig.isEmerchGlobalEnabled(),
        endCapLabel = endCapProductLabel,
    )
}

@Composable
fun ProductItemViewCompose(
    productItemViewModel: ProductItemViewModel,
    cellProductCartRendering: CellProductCartRendering? = null,
) {
    val cellRendering = cellProductCartRendering
        ?: if (!productItemViewModel.showSimilarProducts) {
            CellProductCartRendering.ALTERNATIVES_PREVIEW
        } else if (productItemViewModel.isInSlider) {
            CellProductCartRendering.SLIDER
        } else {
            CellProductCartRendering.SHELF
        }
    CellProduct(
        cellModel = productItemViewModel.cellModel,
        shoppingListAllowed = productItemViewModel.isUserConnected,
        cartRendering = cellRendering,
        listener = { cellProductActions, cellProductModel ->
            when (cellProductActions) {
                CellProductActions.PRODUCT ->
                    productItemViewModel.listener?.onShowDetails(
                        productItemViewModel.cellModel.product,
                    )

                CellProductActions.SHOPPING_LIST ->
                    productItemViewModel.onAddToShoppingListCLick()

                CellProductActions.ADD_CART ->
                    productItemViewModel.onShoppingCartClick()

                CellProductActions.ADD_CART_QUANTITY ->
                    productItemViewModel.onShoppingCartQuantityClick()

                CellProductActions.ALTERNATIVES ->
                    productItemViewModel.onRecommendationClick()

                DELETE -> {
                }

                COMMENT -> {
                }
            }
        },
        isAddToCartEnabled = productItemViewModel.addToCartVisibility,
        showProspectusMention = productItemViewModel.mentionProspectusVisibility,
    )
}

@Composable
fun CellProduct(
    viewModel: ProductCellViewModel,
    modifier: Modifier = Modifier,
) {
    CellProduct(
        modifier = modifier,
        state = viewModel.state,
        listener = viewModel.listener,
    )
}

@Composable
fun CellProductSlider(
    viewModel: ProductCellViewModel,
    modifier: Modifier = Modifier,
) {
    CellProductSlider(
        state = viewModel.state,
        listener = viewModel.listener,
        modifier = modifier,
        isCartScope = true,
    )
}

fun CellProductModel.toCellProductUiState(
    cartRendering: CellProductCartRendering,
    showProspectusMention: Boolean = false,
    shoppingListAllowed: Boolean,
    customOffer: Boolean = false,
    isAddToCartEnabled: Boolean = true,
): CellProductUiState {
    return this.product.toCellProductUiState(
        cartRendering = cartRendering,
        quantityLabel = this.quantityLabel,
        quantity = this.quantity,
        shoppingListAllowed = shoppingListAllowed,
        strikeThroughPrice = this.priceOrigin?.toString(),
        price = this.price.toString(),
        customOffer = customOffer,
        highlightBenefit = this.highlightBenefit,
        isAddToCartEnabled = isAddToCartEnabled,
        showProspectusMention = showProspectusMention,
    )
}

object CellProductReworkHelper {
    var isCellProductReworkEnabled = false
    init {
        val lifecycle = ProcessLifecycleOwner.get().lifecycle
        lifecycle.coroutineScope.launch(Dispatchers.IO) {
            updateFeatureFlippingValue()
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                updateFeatureFlippingValue()
            }
        }
    }
    private fun updateFeatureFlippingValue() {
        isCellProductReworkEnabled = FeatureFlippingConfig.isCellProductReworkEnabled()
    }
}
