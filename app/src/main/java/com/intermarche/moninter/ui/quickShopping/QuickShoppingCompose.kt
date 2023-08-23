package com.intermarche.moninter.ui.quickShopping

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ScrollableTabRow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.pagerTabIndicatorOffset
import com.google.accompanist.pager.rememberPagerState
import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.ui.designsystem.ItmTab
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.primary
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.HorizontalLoadingBar
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.launch
import java.util.Currency

@Composable
fun QuickShoppingScreen(
    viewmodel: QuickShoppingViewModel,
    quickShoppingActions: (QuickShoppingActions) -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listenerTracking: (String) -> Unit,
) {
    val lastOrder = viewmodel.lastOrderDataHolder
    val favoriteProducts = viewmodel.favoritesDataHolder
    val shoppingListItems = viewmodel.shoppingListDataHolder

    QuickShoppingMainScreen(
        lastOrderData = lastOrder,
        favoritesProductData = favoriteProducts,
        shoppingListItems = shoppingListItems,
        isUserConnected = viewmodel.isUserSignedIn(),
        quickShoppingActions = quickShoppingActions,
        listener = listener,
        listenerTracking = listenerTracking,
    )
}

@OptIn(ExperimentalPagerApi::class, kotlinx.coroutines.InternalCoroutinesApi::class)
@Composable
fun QuickShoppingMainScreen(
    lastOrderData: QuickShoppingLastOrderUiState,
    favoritesProductData: QuickShoppingFavoritesUiState,
    shoppingListItems: QuickShoppingListsUiState,
    isUserConnected: Boolean,
    quickShoppingActions: (QuickShoppingActions) -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listenerTracking: (String) -> Unit,
) {
    val pages = arrayListOf(
        stringResource(id = R.string.quick_shopping_tab_last_order),
        stringResource(id = R.string.quick_shopping_tab_fav),
        stringResource(id = R.string.quick_shopping_tab_list),
    )

    MonInterTheme {
        Column {
            val scope = rememberCoroutineScope()
            val pagerState = rememberPagerState()

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.currentPage }.collect { page ->
                    listenerTracking.invoke(pages[page].toSlugify())
                    if (page == pages.lastIndex) {
                        quickShoppingActions.invoke(QuickShoppingActions.DisplayedShoppingList)
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                contentColor = primary,
                edgePadding = 0.dp,
                backgroundColor = ItmColors.white,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier.pagerTabIndicatorOffset(pagerState, tabPositions),
                    )
                },
            ) {
                pages.forEachIndexed { index, title ->
                    ItmTab(
                        text = title,
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                    )
                }
            }
            HorizontalPager(
                count = pages.size,
                state = pagerState,
            ) { page ->
                when (page) {
                    0 -> {
                        CreateLastOrderView(
                            lastOrderData = lastOrderData,
                            isUserConnected = isUserConnected,
                            quickShoppingActions = quickShoppingActions,
                            listener = listener,
                        )
                    }
                    1 -> {
                        CreateFavouritesProductsView(
                            listProducts = favoritesProductData.listCellProducts,
                            isUserConnected = isUserConnected,
                            quickShoppingActions = quickShoppingActions,
                            listener = listener,
                        )
                    }
                    2 -> {
                        CreateShoppingListView(
                            shoppingListItems.listItem,
                            quickShoppingActions,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreateLastOrderView(
    lastOrderData: QuickShoppingLastOrderUiState,
    isUserConnected: Boolean,
    quickShoppingActions: (QuickShoppingActions) -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit,
) {
    val listProducts = lastOrderData.listCellProducts
    val availableProducts = lastOrderData.filteredAvailableProductsQuantity
    val availableProductsPrice = lastOrderData.filteredAvailableProductsPrice
    val loading = lastOrderData.loading
    val error = lastOrderData.error

    if (error != null) {
        EmptyState(
            titleRes = R.string.error_operation_failed_title,
            descRes = R.string.error_unexpected,
            imageRef = R.drawable.img_warning_connect,
            primaryActionLabelRes = R.string.retry,
            primaryAction = { quickShoppingActions.invoke(QuickShoppingActions.RetryLastOrder) },
        )
    } else if (listProducts != null) {
        ConstraintLayout(modifier = Modifier.fillMaxSize()) {
            val bottomBar = createRef()
            Card(
                elevation = CardDefaults.cardElevation(16.dp),
                shape = RoundedCornerShape(0.0F),
                modifier = Modifier.constrainAs(bottomBar) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
            ) {
                QuickShoppingAddAll(
                    availableProducts,
                    availableProductsPrice,
                ) { quickShoppingActions.invoke(QuickShoppingActions.AddAllProducts) }
            }
            LazyColumn(
                modifier = Modifier.constrainAs(createRef()) {
                    top.linkTo(parent.top)
                    bottom.linkTo(bottomBar.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                },
            ) {
                if (loading) {
                    item {
                        HorizontalLoadingBar()
                    }
                }
                items(listProducts) { product ->
                    CellProduct(
                        cellModel = product,
                        shoppingListAllowed = isUserConnected,
                        listener = listener,
                    )
                    Divider(color = ItmColors.grey50)
                }
            }
        }
    }
}

@Composable
fun CreateFavouritesProductsView(
    listProducts: List<CellProductModel>?,
    isUserConnected: Boolean,
    quickShoppingActions: (QuickShoppingActions) -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit,
) {
    if (listProducts == null || listProducts.isEmpty()) {
        EmptyState(
            titleRes = R.string.usual_products_empty_state_title,
            descRes = R.string.usual_products_empty_state_msg,
            imageRef = R.drawable.img_usual_products,
            primaryActionLabelRes = R.string.usual_products_empty_state_action,
            primaryAction = { quickShoppingActions.invoke(QuickShoppingActions.GoShopping) },
        )
    } else {
        ConstraintLayout(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.constrainAs(createRef()) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                },
            ) {
                items(listProducts) { product ->
                    CellProduct(
                        cellModel = product,
                        shoppingListAllowed = isUserConnected,
                        listener = listener,
                    )
                    Divider(color = ItmColors.grey50)
                }
            }
        }
    }
}

@Composable
fun CreateShoppingListView(
    shoppingLists: List<ShoppingListItem>?,
    quickShoppingActions: (QuickShoppingActions) -> Unit,
) {
    if (shoppingLists == null || shoppingLists.isEmpty()) {
        EmptyState(
            titleRes = R.string.quick_shopping_list_empty_title,
            descRes = R.string.quick_shopping_list_empty_message,
            imageRef = R.drawable.ic_quick_shopping_list_empty,
            primaryActionLabelRes = R.string.quick_shopping_list_empty_create,
            primaryAction = { quickShoppingActions.invoke(QuickShoppingActions.CreateShoppingList) },
        )
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Row(
                    verticalAlignment = CenterVertically,
                    modifier = Modifier
                        .padding(12.dp)
                        .clickable {
                            quickShoppingActions.invoke(QuickShoppingActions.CreateShoppingList)
                        },
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_quick_shopping_add_list),
                        contentDescription = null,
                    )
                    Text(
                        stringResource(id = R.string.add_shopping_list_popup_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ItmColors.primary,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
            items(shoppingLists) { shoppingItem ->
                Row(
                    verticalAlignment = CenterVertically,
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth()
                        .clickable {
                            val seeDetail = QuickShoppingActions.SeeShoppingListDetail(shoppingItem)
                            quickShoppingActions.invoke(seeDetail)
                        },
                ) {
                    Column(modifier = Modifier.weight(9f)) {
                        Text(
                            shoppingItem.libelle,
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                        val productsText = quantityStringResource(
                            R.plurals.product_list_header_results_nbr,
                            shoppingItem.nbProduct,
                            shoppingItem.nbProduct,
                        )
                        Text(
                            text = productsText,
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.chevron_right),
                        contentDescription = null,
                        modifier = Modifier.weight(1f),
                    )
                }
                Divider(color = ItmColors.grey50)
            }
        }
    }
}

@Composable
fun QuickShoppingAddAll(
    products: Int?,
    price: Double?,
    addAllListener: () -> Unit,
) {
    Row(
        verticalAlignment = CenterVertically,
        modifier = Modifier
            .background(color = white)
            .padding(8.dp),
    ) {
        Text(
            stringResource(id = R.string.quick_shopping_total),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .padding(start = 8.dp)
                .weight(1f)
                .align(CenterVertically),
        )
        Text(
            PriceFormatter.format(
                locale = countryLocale,
                currency = Currency.getInstance("EUR"),
                price = price
                    ?: 0.0,
            ),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(2f)
                .align(CenterVertically),
        )
        ItmFilledButton(
            stringResource(
                id = R.string.quick_shopping_add_all,
                products
                    ?: 0,
            ),
            onClick = addAllListener,
            modifier = Modifier.weight(3f),
        )
    }
}
