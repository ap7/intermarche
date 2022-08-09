package com.intermarche.moninter.ui.store.shop

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Composable
fun ShopDefaultProductListScreen(
    list: List<CellProductModel>,
    shoppingListAllowed: Boolean,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listState: LazyListState? = null
) {
    LazyColumn(Modifier.fillMaxSize(), state = listState ?: rememberLazyListState()) {
        items(list, { productCell: CellProductModel ->
            productCell.product.let { product ->
                product.itemId ?: product.idProduit
            }
        }) { productCell ->
            CellProduct(
                cellModel = productCell,
                shoppingListAllowed = shoppingListAllowed,
                listener = listener
            )
            Divider(color = ItmColors.grey50)
        }
    }
}
