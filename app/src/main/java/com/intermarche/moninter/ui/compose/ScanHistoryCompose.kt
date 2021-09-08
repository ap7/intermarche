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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.DP_12
import com.intermarche.moninter.utils.boldOpen

interface ScanHistoryCellProductListener : CellProductActionListener {
    fun onDeleteClicked(cellProductModel: CellProductModel)
    fun onDeleteAll()
}

/**
 * @see CellProductComposePreview (not linkable since debug package)
 * for preview with meaningful data
 */
@Composable
fun ScanHistoryCellProductList(
    listProducts: List<CellProductModel>?,
    isUserConnected: Boolean = false,
    loading: Boolean = true,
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
