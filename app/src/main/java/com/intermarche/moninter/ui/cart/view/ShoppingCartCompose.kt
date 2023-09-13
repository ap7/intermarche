package com.intermarche.moninter.ui.cart.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidViewBinding
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.databinding.ShoppingCartAnimationsBinding
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.cart.CartHeaderUiState
import com.intermarche.moninter.ui.cart.CartUiState
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartUiState
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.advertising.TensionCartBanner
import com.intermarche.moninter.ui.cart.decoratePriceBeforeDiscount
import com.intermarche.moninter.ui.cart.uncategorized
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedIconButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.organisms.DialogProductList
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateFromModel
import com.intermarche.moninter.ui.designsystem.organisms.MoreMenu
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.showMoreInfosOnClick
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.product.productcell.CartCellProduct
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.product.productcell.CellProductReworkHelper
import com.intermarche.moninter.ui.product.productcell.toCellProductUiState
import com.intermarche.moninter.ui.shared.views.benefitsrecap.BenefitsRecap
import com.intermarche.moninter.ui.utils.ItmSnackbarHost
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.min

@Composable
private fun ShoppingCartDialogs(
    state: ShoppingCartUiState,
    onExceededItemsViewed: () -> Unit,
    onContinueWithoutServicePromo: () -> Unit,
    onUnavailableServicePromoItemsViewed: () -> Unit,
    onStockChangedViewed: () -> Unit,
) {
    state.apply {
        when {
            exceededItems != null -> ExceededItemsDialog(exceededItems, onExceededItemsViewed)
            stockChangedItems != null -> StockChangedDialog(stockChangedItems, onStockChangedViewed)
            unavailableServicePromoItems != null ->
                UnavailableServicePromoItemsDialog(
                    unavailableServicePromoItems,
                    onContinueWithoutServicePromo,
                    onUnavailableServicePromoItemsViewed,
                )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Suppress("LongParameterList")
@Composable
fun ShoppingCartScreen(
    viewModel: ShoppingCartViewModel,
    snackbarData: Flow<SnackBarComposeDataHolder>,
    state: ShoppingCartUiState,
    footerAction: () -> Unit,
    onExceededItemsViewed: () -> Unit,
    onContinueWithoutServicePromo: () -> Unit,
    onUnavailableServicePromoItemsViewed: () -> Unit,
    onStockChangedViewed: () -> Unit,

    onClickGoToProductCategory: (ProductCategory) -> Unit,
    onClickChangeSubstitution: () -> Unit,
    onClickFidelityIncentive: () -> Unit,
    onClickDeleteAllUnavailableItems: () -> Unit,

    onClickSearch: () -> Unit,
    onClickBack: () -> Unit,
    onRefresh: () -> Unit,
    listener: (CellProductActions, ShoppingCart.Item) -> Unit,
    listenerLuckyCart: (CellProductActions, ShoppingCart.Item) -> Unit,
) {
    val scope = rememberCoroutineScope()

    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = BottomSheetState(BottomSheetValue.Collapsed),
    )

    state.apply {
        BottomSheetScaffold(
            topBar = {
                TopAppBarBack(
                    titleRes = R.string.shopping_cart_title,
                    onBack = onClickBack,
                    actionIcon = if (state.eCommerceAvailable) R.drawable.ic_search_filled else null,
                    actionContentDescription = R.string.search,
                    onClickAction = onClickSearch,
                )
            },
            snackbarHost = { ItmSnackbarHost(snackbarData) },
            scaffoldState = bottomSheetScaffoldState,
            sheetPeekHeight = if (state.eCommerceAvailable && state.carts.isNotEmpty()) 72.dp else 0.dp,
            sheetBackgroundColor = ItmColors.grey50,
            sheetContent = {
                CheckoutFooter(
                    state = state.footerUiState.copy(onClick = footerAction),
                    isExpanded = bottomSheetScaffoldState.bottomSheetState.isExpanded,
                    onToggleExpand = { expand ->
                        scope.launch {
                            if (expand) {
                                bottomSheetScaffoldState.bottomSheetState.expand()
                            } else {
                                bottomSheetScaffoldState.bottomSheetState.collapse()
                            }
                        }
                    },
                    columnScope = this,
                )
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            val paddedModifier = Modifier.padding(paddingValues = it)
            state.emptyState?.let {
                EmptyStateFromModel(it, modifier = paddedModifier)
            } ?: run {
                if (state.isLoadingMain || state.carts.isEmpty()) {
                    ItmLoaderLarge(modifier = paddedModifier.background(color = ItmColors.shadeWhite75))
                } else {
                    FilledCartView(
                        viewModel = viewModel,
                        modifier = paddedModifier.fillMaxWidth(),
                        carts = carts,
                        animationsViewModel = animationsViewModel,
                        isAlcoholPresent = isAlcoholPresent,
                        isRefreshing = isRefreshing,
                        onClickGoToProductCategory = onClickGoToProductCategory,
                        onClickChangeSubstitution = onClickChangeSubstitution,
                        onClickFidelityIncentive = onClickFidelityIncentive,
                        onClickDeleteAllUnavailableItems = onClickDeleteAllUnavailableItems,
                        onRefresh = onRefresh,
                        listener = listener,
                        listenerLuckyCart = listenerLuckyCart,
                    )
                }
            }
        }

        dialogState?.let { ItmDialog(error = it) }

        ShoppingCartDialogs(
            state = state,
            onExceededItemsViewed = onExceededItemsViewed,
            onContinueWithoutServicePromo = onContinueWithoutServicePromo,
            onUnavailableServicePromoItemsViewed = onUnavailableServicePromoItemsViewed,
            onStockChangedViewed = onStockChangedViewed,
        )
    }
}

@Suppress("LongParameterList")
@Composable
fun FilledCartView(
    viewModel: ShoppingCartViewModel,
    modifier: Modifier = Modifier,
    carts: List<CartUiState>,
    animationsViewModel: ShoppingCartAnimationsViewModel?,
    isAlcoholPresent: Boolean,
    isRefreshing: Boolean,
    onClickGoToProductCategory: (ProductCategory) -> Unit,
    onClickChangeSubstitution: () -> Unit,
    onClickFidelityIncentive: () -> Unit,
    onClickDeleteAllUnavailableItems: () -> Unit,
    onRefresh: () -> Unit,
    listener: (CellProductActions, ShoppingCart.Item) -> Unit,
    listenerLuckyCart: (CellProductActions, ShoppingCart.Item) -> Unit,
) {
    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing),
        onRefresh = onRefresh,
    ) {
        LazyColumn(modifier = modifier.background(ItmColors.grey50)) {
            animationsViewModel?.let {
                item(key = "Animations") {
                    AndroidViewBinding(
                        factory = ShoppingCartAnimationsBinding::inflate,
                        update = { setVariable(BR.model, it) },
                    )
                    ItmDivider()
                }
            }

            carts.forEach { cartUiState ->
                cartUiState.apply {
                    item(key = "CartHeader: ${cartHeaderUiState.sellerId}") {
                        CartHeader(state = cartHeaderUiState)
                        ItmDivider()
                    }

                    benefits?.let {
                        item(key = "Benefit: ${cartHeaderUiState.sellerId}") {
                            BenefitsRecap(
                                benefits = benefits,
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                onClickFidelityIncentive = onClickFidelityIncentive,
                            )
                            ItmDivider()
                        }
                    }

                    // Unavailables products
                    unavailableItems?.let { items ->
                        item(key = "UnavailableItms: ${cartHeaderUiState.sellerId}") {
                            UnavailableItems(
                                items = items,
                                expanded = unavailableItemsExpanded,
                                onClickDeleteAllUnavailableItems = onClickDeleteAllUnavailableItems,
                                onClickExpand = { onClickExpandUnvailableItems(it, sellerId) },
                                listener = listener,
                            )
                        }
                    }

                    userAcceptsGlobalSubstitution?.let {
                        item(key = "Substitution: ${cartHeaderUiState.sellerId}") {
                            SubstitutionView(
                                acceptCartSubstitution = it,
                                onClickChangeSubstitution = onClickChangeSubstitution,
                            )
                            ItmDivider()
                        }
                    }

                    itemsByUniverse.forEach { (universe, items) ->
                        item(key = "CategoryHeader: ${cartHeaderUiState.sellerId} - ${universe.id}") {
                            CategoryHeader(
                                label = stringResource(
                                    R.string.shopping_cart_list_header_available,
                                    if (universe == uncategorized) {
                                        stringResource(
                                            R.string.universe_unclassified,
                                        )
                                    } else {
                                        universe.name
                                    },
                                    items.size,
                                ),
                                onClickGoToShelf = if (universe != uncategorized) {
                                    ({ onClickGoToProductCategory(universe) })
                                } else {
                                    null
                                },
                            )
                            ItmDivider()
                        }

                        items(
                            key = { item -> "Item: ${item.product.itemId}" },
                            items = items,
                        ) { item ->
                            ProductCell(item, listener)
                            ItmDivider()
                        }
                    }
                }
            }
            if (isAlcoholPresent) {
                item(key = "AlcoholBanner") {
                    AlcoholBanner()
                    ItmDivider()
                }
            }

            item(key = "TensionCartBanner") {
                TensionCartBanner(
                    viewModel = viewModel.tensionCartViewModel,
                    listener = listenerLuckyCart,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun UnavailableItemsDivider() {
    ItmDivider(
        modifier = Modifier.padding(horizontal = 8.dp),
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CartHeader(state: CartHeaderUiState) {
    state.apply {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .height(32.dp)
                        .width(16.dp),
                ) {
                    drawCircle(
                        color = ItmColors.primary,
                        radius = size.width,
                        center = Offset(x = 0f, y = size.height / 2),
                    )
                }
                TextContentLB(labelResData = stringRes(R.string.op_cart_header_title, sellerName))
                Spacer(modifier = Modifier.weight(1f))
                cartsIndex?.let { TextContentMB(labelResData = it) }
                onClickClearCart?.let {
                    MoreMenu(
                        actions = listOf(
                            stringResource(R.string.shopping_cart_menu_empty) to {
                                it(sellerId, sellerName)
                            },
                        ),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 32.dp, end = 16.dp),
            ) {
                TextContentLB(price)
                Spacer(modifier = Modifier.weight(1f))
                TextContentSR(
                    pluralStringResource(
                        R.plurals.op_cart_header_product_number,
                        productsCount,
                        productsCount,
                    ),
                )
            }
            remainingAmountForFreeDelivery?.let {
                val inlineContentId = "inlineContentId"
                TextContentMSB(
                    labelAnnotatedString = toAnnotatedString(labelResData = it.message)
                        .plus(buildAnnotatedString { appendInlineContent(inlineContentId) }),
                    color = ItmColors.positiveColor,
                    inlineContent = mapOf(
                        inlineContentId to InlineTextContent(
                            Placeholder(
                                width = 16.sp,
                                height = 16.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.TextBottom,
                            ),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_information_filled),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = ItmColors.positiveColor,
                            )
                        },
                    ),
                    modifier = Modifier.padding(start = 32.dp, end = 16.dp, top = 8.dp).showMoreInfosOnClick(
                        activated = true,
                        title = it.moreInfosTitle,
                        message = it.moreInfosMessage,
                    ),
                )
            }
        }
    }
}

@Composable
internal fun CategoryHeader(
    label: String,
    onClickGoToShelf: (() -> Unit)?,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .height(40.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        TextContentSB(
            label,
            modifier = Modifier.weight(1f),
        )
        onClickGoToShelf?.let {
            ItmTextButton(
                labelRes = R.string.go_to_rayon,
                onClick = it,
            )
        }
    }
}

@Composable
internal fun AlcoholBanner() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
    ) {
        Image(painterResource(R.drawable.illu_alcohol_shelf), null)
    }
}

@Composable
internal fun SubstitutionView(
    acceptCartSubstitution: Boolean,
    onClickChangeSubstitution: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white),
    ) {
        Image(
            painterResource(id = R.drawable.ic_substituion_cart),
            null,
            modifier = Modifier
                .padding(start = 16.dp)
                .size(32.dp),
        )

        TextContentSB(
            labelRes =
            if (acceptCartSubstitution) {
                R.string.shopping_cart_list_accepts_substitution
            } else {
                R.string.shopping_cart_list_refuses_substitution
            },
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
        )

        ItmTextButton(
            labelRes = R.string.shopping_cart_list_update_substitution,
            onClick = onClickChangeSubstitution,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun UnavailableItems(
    items: List<ShoppingCart.Item>,
    expanded: Boolean,
    onClickDeleteAllUnavailableItems: () -> Unit,
    onClickExpand: (Boolean) -> Unit,
    listener: (CellProductActions, ShoppingCart.Item) -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .border(
                border = BorderStroke(2.dp, ItmColors.warningColor),
                shape = RoundedCornerShape(8.dp),
            )
            .background(color = ItmColors.white)
            .padding(top = 16.dp),
    ) {
        Row(
            horizontalArrangement = spacedBy(8.dp),
            modifier = Modifier
                .padding(bottom = 8.dp)
                .padding(horizontal = 16.dp),
        ) {
            Icon(
                painterResource(R.drawable.ic_warning_filled),
                null,
                tint = ItmColors.warningColor,
            )

            TextContentMB(
                pluralStringResource(
                    R.plurals.shopping_cart_unavailable_products_title,
                    items.size,
                    items.size,
                ),
            )
        }

        TextContentSR(
            labelString = pluralStringResource(
                R.plurals.shopping_cart_unavailable_products_message,
                items.size,
            ),
            color = ItmColors.grey600,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
        )

        if (!expanded) {
            CollapsedUnavailableItems(
                items = items,
                onClickExpand = onClickExpand,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
            )
        } else {
            items.forEachIndexed { index, item ->
                ProductCell(item, listener)
                if (index < items.lastIndex) {
                    UnavailableItemsDivider()
                }
            }

            if (items.size > 1) {
                ItmTextButton(
                    labelRes = R.string.shopping_cart_unavailable_product_delete_all_cta,
                    onClick = onClickDeleteAllUnavailableItems,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(end = 8.dp),
                )
            }
        }
    }
}

private const val MAX_UNVAILABLE_THUMBNAILS = 4

/**
 * This is temporary until we unify the Product Cell
 * It is for now Feature Flipped, and tunnel should use shopping product cell for now
 */
@Composable
private fun ProductCell(
    item: ShoppingCart.Item,
    listener: (CellProductActions, ShoppingCart.Item) -> Unit,
) {
    if (CellProductReworkHelper.isCellProductReworkEnabled) {
        CellProduct(
            state = item.product.toCellProductUiState(
                cartRendering = CellProductCartRendering.CART,
                quantityLabel = item.getQuantityLabel(),
                quantity = item.quantityIncrementCount,
                strikeThroughPrice = item
                    .decoratePriceBeforeDiscount(countryLocale, currency)?.toString(),
                price = PriceFormatter.itmPriceFormat(price = item.price),
                hasComment = !item.comment.isNullOrBlank(),
            ),
            listener = { action, _ -> listener(action, item) },
            modifier = Modifier.padding(vertical = 8.dp),
        )
    } else {
        CartCellProduct(
            item = item,
            listener = listener,
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun CollapsedUnavailableItems(
    items: List<ShoppingCart.Item>,
    onClickExpand: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val productsImages = items.subList(0, min(MAX_UNVAILABLE_THUMBNAILS, items.size))
        .map { it.product.imageUrl }
    val countRemaining = items.size - productsImages.size
    Row(
        horizontalArrangement = spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        productsImages.forEach { imageUrl ->
            LoadImage(
                imageUrl = imageUrl,
                imagePlaceholders = ImageLoadingPlaceholders(
                    previewPlaceHolder = R.drawable.ic_product_no_visual,
                    error = R.drawable.ic_product_no_visual,
                ),
                modifier = Modifier.size(48.dp),
            )
        }

        if (countRemaining > 0) {
            TextContentLR(
                labelString = "+$countRemaining",
                color = ItmColors.grey400,
                modifier = Modifier.padding(8.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        SecondaryOutlinedIconButton(
            iconRes = com.intermarche.moninter.design_system.R.drawable.ic_chevron_down,
            onClick = { onClickExpand(true) },
        )
    }
}

@Composable
fun ExceededItemsDialog(
    exceededItems: List<ShoppingCart.Item>,
    dismiss: () -> Unit,
) {
    DialogProductList(
        onDismissRequest = dismiss,
        titleString = quantityStringResource(
            R.plurals.exceededitems_products_count,
            exceededItems.size,
            exceededItems.size,
        ),
        messageString = quantityStringResource(R.plurals.exceededitems_message, exceededItems.size),
        products = exceededItems,
        primaryActionLabelRes = R.string.understood,
    )
}

@Composable
fun UnavailableServicePromoItemsDialog(
    products: List<ShoppingCart.Item>,
    primaryAction: () -> Unit,
    cancel: () -> Unit,
) {
    DialogProductList(
        onDismissRequest = cancel,
        titleRes = R.string.shopping_cart_unavailable_service_promo_title,
        messageString = quantityStringResource(
            R.plurals.shopping_cart_unavailable_service_promo_message,
            products.size,
        ),
        products = products,
        primaryActionLabelString = quantityStringResource(
            R.plurals.shopping_cart_unavailable_service_promo_cta,
            products.size,
        ),
        primaryAction = primaryAction,
        secondaryActionLabelRes = R.string.shopping_cart_unavailable_service_promo_cancel,
        secondaryAction = cancel,
    )
}

@Composable
fun StockChangedDialog(
    products: List<ShoppingCart.Item>,
    dismiss: () -> Unit,
) {
    DialogProductList(
        onDismissRequest = dismiss,
        titleString = quantityStringResource(R.plurals.stock_changed_dialog_title, products.size),
        messageString = quantityStringResource(
            R.plurals.stock_changed_dialog_message,
            products.size,
        ),
        products = products,
        primaryActionLabelRes = R.string.stock_changed_dialog_button,
    )
}
