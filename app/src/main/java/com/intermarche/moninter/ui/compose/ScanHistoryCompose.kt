package com.intermarche.moninter.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.scan.ScanHistoryViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.DP_12
import com.intermarche.moninter.utils.boldOpen

interface ScanHistoryCellProductListener : CellProductActionListener {
    fun onDeleteClicked(cellProductModel: CellProductModel)
    fun onDeleteAll()
}

@Composable
fun ScanHistoryActivityList(viewmodel: ScanHistoryViewModel, listener: ScanHistoryCellProductListener) {
    val listProductsState = viewmodel.listCellProductsScanned.observeAsState()
    val loadingState = viewmodel.loading.observeAsState()

    ScanHistoryList(listProducts = listProductsState.value, isUserConnected = viewmodel.isUserSignedIn(), loading = loadingState.value ?: true, listener = listener)
}


@Composable
fun ScanHistoryList(
    listProducts: List<CellProductModel>?,
    isUserConnected: Boolean,
    loading: Boolean,
    listener: ScanHistoryCellProductListener
) {
    if (loading) {
        LoadingProductList(loading)
    }

    listProducts?.let {
        if (it.isNotEmpty()) {
            LazyColumn {
                item {
                    CreateScanHistoryHeader(listProducts, listener)
                }
                items(listProducts) { product ->
                    // Actions available in overflow
                    val listItemsMenu = arrayListOf<Pair<String, () -> Unit>>()
                    listItemsMenu.add(
                        Pair(stringResource(id = R.string.scan_history_delete), {
                            listener.onDeleteClicked(product)
                        })
                    )

                    CellProduct(
                        cellModel = product,
                        isUserConnected = isUserConnected,
                        listener = listener,
                        listActionsOverflow = listItemsMenu
                    )
                    Divider(color = colorResource(id = R.color.light_grey))
                }
            }
        } else {
            MaterialTheme(colors = lightColors(colorResource(id = R.color.accent))) {
                EmptyStateCellList()
            }
        }
    }
}

@Composable
fun CreateScanHistoryHeader(
    listProducts: List<CellProductModel>,
    listener: ScanHistoryCellProductListener
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(id = R.color.background_grey))
            .padding(DP_12)
    ) {
        Text(
            text = stringResource(id = R.string.scan_history_nb_products, listProducts.size),
            fontFamily = boldOpen,
            color = colorResource(id = R.color.intermarche_grey),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterStart)
        )
        Text(
            text = stringResource(id = R.string.scan_history_empty),
            color = colorResource(id = R.color.intermarche_basket_red),
            fontFamily = boldOpen,
            fontSize = 14.sp,
            modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable {
                        listener.onDeleteAll()
                    }
        )
    }
}


@Preview
@Composable
fun PreviewLoading() {
    ScanHistoryList(listProducts = null, false, true, previewListener)
}

@Preview
@Composable
fun PreviewEmpty() {
    ScanHistoryList(listProducts = arrayListOf(), false, false, previewListener)
}

@Preview
@Composable
fun PreviewProductTiles() {
    ScanHistoryList(listProducts = arrayListOf(previewCell1, previewCell2, previewCell3, previewCell4), false, false, previewListener)
}

val previewListener = object : ScanHistoryCellProductListener {
    override fun onTileClicked(cellProductModel: CellProductModel) {}
    override fun onDeleteClicked(cellProductModel: CellProductModel) {}
    override fun onDeleteAll() {}
    override fun onRetry() {}
    override fun onShoppingListClicked(cellProductModel: CellProductModel) {}
    override fun onAddToCartClicked(cellProductModel: CellProductModel) {}
    override fun onAddToCartQuantityClicked(cellProductModel: CellProductModel) {}
    override fun onAlternativesClicked(cellProductModel: CellProductModel) {}
}
