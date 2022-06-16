package com.intermarche.moninter.ui.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.HorizontalLoadingBar
import com.intermarche.moninter.ui.designsystem.utils.DP_12
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.product.productcell.listPreviewCells
import com.intermarche.moninter.ui.product.productcell.listenerCell
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Composable
fun ScanHistoryActivityList(
    viewmodel: ScanHistoryViewModel,
    listenerDelete: () -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit
) {
    val listProductsState = viewmodel.listCellProductsScanned.observeAsState()
    val loadingState = viewmodel.loading.observeAsState()

    ScanHistoryList(
        listProducts = listProductsState.value,
        isUserConnected = viewmodel.isUserSignedIn(),
        loading = loadingState.value ?: true,
        listenerDelete = listenerDelete,
        listener = listener
    )
}

@Composable
fun ScanHistoryList(
    listProducts: List<CellProductModel>?,
    isUserConnected: Boolean,
    loading: Boolean,
    listenerDelete: () -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit
) {
    MonInterTheme {
        if (loading) {
            HorizontalLoadingBar()
        }

        listProducts?.let {
            if (it.isNotEmpty()) {
                LazyColumn {
                    item {
                        CreateScanHistoryHeader(listProducts, listenerDelete)
                    }
                    items(
                        items = listProducts,
                        key = { item ->
                            item.product.idProduit
                        }
                    ) { product ->
                        // Actions available in overflow
                        val listItemsMenu = arrayListOf<Pair<String, () -> Unit>>()
                        listItemsMenu.add(
                            Pair(stringResource(id = R.string.scan_history_delete)) {
                                listener.invoke(CellProductActions.DELETE, product)
                            }
                        )

                        CellProduct(
                            cellModel = product,
                            isUserConnected = isUserConnected,
                            listener = listener,
                            listActionsOverflow = listItemsMenu,
                            cartRendering = CellProductCartRendering.SCAN_HISTORY
                        )
                        Divider(color = ItmColors.grey50)
                    }
                }
            } else {
                EmptyState(
                    R.string.scan_history_empty_title,
                    buildAnnotatedString {
                        val wording = stringResource(id = R.string.scan_history_empty_message)
                        val boldWording =
                            stringResource(id = R.string.scan_history_empty_message_bold)
                        append(wording)
                        addStyle(
                            SpanStyle(fontFamily = opensansFont, fontWeight = FontWeight.Bold),
                            start = wording.indexOf(boldWording),
                            end = wording.indexOf(boldWording) + boldWording.length
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun CreateScanHistoryHeader(
    listProducts: List<CellProductModel>,
    listenerDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.grey100)
            .padding(DP_12)
    ) {
        val resources = LocalContext.current.resources
        val text = quantityStringResource(
            R.plurals.product_list_header_results_nbr, listProducts.size, listProducts.size
        )
        Text(
            text = text,
            color = ItmColors.grey700,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterStart)
        )
        Text(
            text = stringResource(id = R.string.scan_history_empty),
            color = ItmColors.red500,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable {
                    listenerDelete.invoke()
                }
        )
    }
}

@Preview
@Composable
fun PreviewLoading() {
    ScanHistoryList(listProducts = null, false, true, {}, listenerCell)
}

@Preview
@Composable
fun PreviewEmpty() {
    ScanHistoryList(listProducts = arrayListOf(), false, false, {}, listenerCell)
}

@Preview
@Composable
fun PreviewProductTiles() {
    ScanHistoryList(listProducts = listPreviewCells, false, false, {}, listenerCell)
}
