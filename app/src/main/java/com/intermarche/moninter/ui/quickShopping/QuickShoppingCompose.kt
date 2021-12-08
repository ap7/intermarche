package com.intermarche.moninter.ui.quickShopping

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ScrollableTabRow
import androidx.compose.material.Tab
import androidx.compose.material.TabRowDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.pagerTabIndicatorOffset
import com.google.accompanist.pager.rememberPagerState
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.compose.CellProduct
import com.intermarche.moninter.ui.compose.CellProductActions
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.PrimaryButton
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Currency
import java.util.Locale

@Composable
fun QuickShoppingScreen(viewmodel: QuickShoppingViewModel,
                        quickShoppingActions: (QuickShoppingActions) -> Unit,
                        listener: (CellProductActions, CellProductModel) -> Unit) {
    val lastOrder = viewmodel.lastOrderDataHolder
    val favoriteProducts = viewmodel.favoritesDataHolder

    QuickShoppingMainScreen(
            lastOrderData = lastOrder,
            favoritesProductData = favoriteProducts,
            isUserConnected = viewmodel.isUserSignedIn(),
            quickShoppingActions = quickShoppingActions,
            listener = listener)
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun QuickShoppingMainScreen(
        lastOrderData: QuickShoppingLastOrderUiState,
        favoritesProductData: QuickShoppingFavoritesUiState,
        isUserConnected: Boolean,
        quickShoppingActions: (QuickShoppingActions) -> Unit,
        listener: (CellProductActions, CellProductModel) -> Unit) {
    val pages = arrayListOf(stringResource(id = R.string.quick_shopping_tab_last_order), stringResource(id = R.string.quick_shopping_tab_fav))

    MonInterTheme {
        Column {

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
                            onClick = { },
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
                                isUserConnected = isUserConnected,
                                quickShoppingActions = quickShoppingActions,
                                listener = listener
                        )
                    }
                    1 -> {
                        CreateFavouritesProductsView(
                                listProducts = favoritesProductData.listCellProducts,
                                isUserConnected = isUserConnected,
                                listener = listener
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
        listener: (CellProductActions, CellProductModel) -> Unit
) {
    listProducts?.let {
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
