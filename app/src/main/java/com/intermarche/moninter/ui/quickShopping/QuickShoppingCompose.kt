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
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ScrollableTabRow
import androidx.compose.material.Tab
import androidx.compose.material.TabRowDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.pagerTabIndicatorOffset
import com.google.accompanist.pager.rememberPagerState
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.ui.compose.CellProduct
import com.intermarche.moninter.ui.compose.CellProductActions
import com.intermarche.moninter.ui.shared.composable.EmptyState
import com.intermarche.moninter.ui.shared.composable.HorizontalLoadingBar
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.PrimaryButton
import com.intermarche.moninter.ui.shared.composable.RegularOpen
import com.intermarche.moninter.ui.shared.composable.boldOpen
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Currency
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun QuickShoppingScreen(viewmodel: QuickShoppingViewModel,
                        quickShoppingActions: (QuickShoppingActions) -> Unit,
                        listener: (CellProductActions, CellProductModel) -> Unit) {
    val lastOrder = viewmodel.lastOrderDataHolder
    val favoriteProducts = viewmodel.favoritesDataHolder
    val shoppingListItems = viewmodel.shoppingListDataHolder

    QuickShoppingMainScreen(
            lastOrderData = lastOrder,
            favoritesProductData = favoriteProducts,
            shoppingListItems = shoppingListItems,
            isUserConnected = viewmodel.isUserSignedIn(),
            quickShoppingActions = quickShoppingActions,
            listener = listener)
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun QuickShoppingMainScreen(
        lastOrderData: QuickShoppingLastOrderUiState,
        favoritesProductData: QuickShoppingFavoritesUiState,
        shoppingListItems: QuickShoppingListsUiState,
        isUserConnected: Boolean,
        quickShoppingActions: (QuickShoppingActions) -> Unit,
        listener: (CellProductActions, CellProductModel) -> Unit) {
    val pages = arrayListOf(stringResource(id = R.string.quick_shopping_tab_last_order), stringResource(id = R.string.quick_shopping_tab_fav), stringResource(id = R.string.quick_shopping_tab_list))

    MonInterTheme {
        Column {
            val scope = rememberCoroutineScope()
            val pagerState = rememberPagerState()
            ScrollableTabRow(
                    selectedTabIndex = pagerState.currentPage,
                    backgroundColor = Color.White,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                                Modifier.pagerTabIndicatorOffset(pagerState, tabPositions)
                        )
                    }
            ) {
                pages.forEachIndexed { index, title ->
                    Tab(
                            text = { Text(title) },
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
                    state = pagerState
            ) { page ->
                when (page) {
                    0 -> {
                        CreateLastOrderView(
                                listProducts = lastOrderData.listCellProducts,
                                availableProducts = lastOrderData.filteredAvailableProductsQuantity,
                                availableProductsPrice = lastOrderData.filteredAvailableProductsPrice,
                                loading = lastOrderData.loading,
                                isUserConnected = isUserConnected,
                                quickShoppingActions = quickShoppingActions,
                                listener = listener
                        )
                    }
                    1 -> {
                        CreateFavouritesProductsView(
                                listProducts = favoritesProductData.listCellProducts,
                                isUserConnected = isUserConnected,
                                quickShoppingActions = quickShoppingActions,
                                listener = listener
                        )
                    }
                    2 -> {
                        CreateShoppingListView(
                                shoppingListItems.listItem, quickShoppingActions
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreateLastOrderView(
        listProducts: List<CellProductModel>?,
        availableProducts: Int?,
        availableProductsPrice: Double?,
        loading: Boolean,
        isUserConnected: Boolean,
        quickShoppingActions: (QuickShoppingActions) -> Unit,
        listener: (CellProductActions, CellProductModel) -> Unit
) {
    listProducts?.let {
        ConstraintLayout(modifier = Modifier.fillMaxSize()) {
            val bottomBar = createRef()
            Card(
                    elevation = 16.dp,
                    modifier = Modifier.constrainAs(bottomBar) {
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }) {
                QuickShoppingAddAll(
                        availableProducts,
                        availableProductsPrice
                ) { quickShoppingActions.invoke(QuickShoppingActions.AddAllProducts) }
            }
            LazyColumn(modifier = Modifier.constrainAs(createRef()) {
                top.linkTo(parent.top)
                bottom.linkTo(bottomBar.top)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            }) {
                if (loading) {
                    item {
                        HorizontalLoadingBar()
                    }
                }
                items(listProducts) { product ->
                    CellProduct(
                            cellModel = product,
                            isUserConnected = isUserConnected,
                            listener = listener
                    )
                    Divider(color = colorResource(id = R.color.light_grey))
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
        listener: (CellProductActions, CellProductModel) -> Unit
) {
    if (listProducts == null || listProducts.isEmpty()) {
        EmptyState(
                titleAnnotated = AnnotatedString(stringResource(id = R.string.usual_products_empty_state_title)),
                descAnnotated = AnnotatedString(stringResource(id = R.string.usual_products_empty_state_msg)),
                imageRef = R.drawable.img_usual_products,
                primaryActionLabelAnnotated = AnnotatedString(stringResource(id = R.string.usual_products_empty_state_action)),
                onClickPrimaryAction = { quickShoppingActions.invoke(QuickShoppingActions.GoShopping) }
        )
    } else {
        ConstraintLayout(modifier = Modifier.fillMaxSize()) {
            LazyColumn(modifier = Modifier.constrainAs(createRef()) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            }) {
                items(listProducts) { product ->
                    CellProduct(
                            cellModel = product,
                            isUserConnected = isUserConnected,
                            listener = listener
                    )
                    Divider(color = colorResource(id = R.color.light_grey))
                }
            }
        }
    }
}


@Composable
fun CreateShoppingListView(
        shoppingLists: List<ShoppingListItem>?,
        quickShoppingActions: (QuickShoppingActions) -> Unit
) {
    if (shoppingLists == null || shoppingLists.isEmpty()) {
        EmptyState(
                titleAnnotated = AnnotatedString(stringResource(id = R.string.quick_shopping_list_empty_title)),
                descAnnotated = AnnotatedString(stringResource(id = R.string.quick_shopping_list_empty_message)),
                imageRef = R.drawable.ic_quick_shopping_list_empty,
                primaryActionLabelAnnotated = AnnotatedString(stringResource(id = R.string.quick_shopping_list_empty_create)),
                onClickPrimaryAction = { quickShoppingActions.invoke(QuickShoppingActions.CreateShoppingList) }
        )
    } else {
        val resources = LocalContext.current.resources
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                                .padding(12.dp)
                                .clickable { quickShoppingActions.invoke(QuickShoppingActions.CreateShoppingList) }
                ) {
                    Image(
                            painter = painterResource(id = R.drawable.ic_quick_shopping_add_list),
                            contentDescription = null
                    )
                    Text(
                            stringResource(id = R.string.add_shopping_list_popup_title),
                            style = MaterialTheme.typography.h4,
                            color = Color.Red,
                            modifier = Modifier.padding(start = 8.dp)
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
                                }
                ) {
                    Column(modifier = Modifier.weight(9f)) {
                        Text(
                                shoppingItem.libelle,
                                fontFamily = boldOpen,
                                fontSize = 14.sp
                        )
                        val productsText = resources.getQuantityString(
                                R.plurals.product_list_header_results_nbr, shoppingItem.nbProduct, shoppingItem.nbProduct
                        )
                        Text(
                                text = productsText,
                                fontFamily = RegularOpen,
                                fontSize = 14.sp
                        )
                    }
                    Image(
                            painter = painterResource(id = R.drawable.ic_small_arrow),
                            contentDescription = null,
                            modifier = Modifier.weight(1f)
                    )
                }
                Divider(color = colorResource(id = R.color.light_grey))
            }
        }
    }
}

@Composable
fun QuickShoppingAddAll(
        products: Int?,
        price: Double?,
        addAllListener: () -> Unit) {
    Row(
            verticalAlignment = CenterVertically,
            modifier = Modifier
                    .background(color = Color.White)
                    .padding(8.dp)
    ) {
        Text(stringResource(id = R.string.quick_shopping_total),
                style = MaterialTheme.typography.body1,
                modifier = Modifier
                        .padding(start = 8.dp)
                        .weight(1f)
                        .align(CenterVertically))
        Text(PriceFormatter.format(locale = Locale.getDefault(), currency = Currency.getInstance("EUR"), price = price
                ?: 0.0),
                style = MaterialTheme.typography.h6,
                modifier = Modifier
                        .weight(2f)
                        .align(CenterVertically))
        PrimaryButton(stringResource(id = R.string.quick_shopping_add_all, products
                ?: 0), onClick = addAllListener, modifier = Modifier.weight(3f))
    }
}
