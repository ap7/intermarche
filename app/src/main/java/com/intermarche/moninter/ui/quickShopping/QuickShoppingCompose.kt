package com.intermarche.moninter.ui.quickShopping

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.compose.CellProduct
import com.intermarche.moninter.ui.compose.CellProductActions
import com.intermarche.moninter.ui.compose.listPreviewCells
import com.intermarche.moninter.ui.compose.listenerCell
import com.intermarche.moninter.ui.shared.composable.HorizontalLoadingBar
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

    QuickShoppingProducts(
            listProducts = lastOrder.listCellProducts,
            availableProducts = lastOrder.filteredAvailableProductsQuantity,
            availableProductsPrice = lastOrder.filteredAvailableProductsPrice,
            isUserConnected = viewmodel.isUserSignedIn(),
            loading = lastOrder.loading,
            quickShoppingActions = quickShoppingActions,
            listener = listener)
}


@Composable
fun QuickShoppingProducts(
        listProducts: List<CellProductModel>?,
        availableProducts: Int?,
        availableProductsPrice: Double?,
        isUserConnected: Boolean,
        loading: Boolean,
        quickShoppingActions: (QuickShoppingActions) -> Unit,
        listener: (CellProductActions, CellProductModel) -> Unit
) {
    MonInterTheme {
        if (loading) {
            HorizontalLoadingBar()
        }

        listProducts?.let {
            if (it.isNotEmpty()) {
                ConstraintLayout(modifier = Modifier.fillMaxSize()) {
                    val (bottomBar) = createRefs()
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
        PrimaryButton(stringResource(id = R.string.quick_shopping_add_all, products ?: 0), onClick = addAllListener, modifier = Modifier.weight(3f))
    }
}

@Preview
@Composable
fun PreviewLoading() {
    QuickShoppingProducts(listProducts = null, null, null, false, true, {}, listenerCell)
}

@Preview
@Composable
fun PreviewEmpty() {
    QuickShoppingProducts(listProducts = arrayListOf(), null, null, false, false, {}, listenerCell)
}

@Preview
@Composable
fun PreviewProductTiles() {
    QuickShoppingProducts(listProducts = listPreviewCells, 53, 123.65, false, false, {}, listenerCell)
}
