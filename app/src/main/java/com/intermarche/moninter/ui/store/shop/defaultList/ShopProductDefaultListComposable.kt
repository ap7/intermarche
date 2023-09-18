package com.intermarche.moninter.ui.store.shop.defaultList

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.shared.views.common.AlcoholBanner
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Composable
fun DefaultProductListScreen(
    modifier: Modifier = Modifier,
    list: List<CellProductModel>,
    shoppingListAllowed: Boolean,
    isAlcoholPresent: Boolean,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listState: LazyListState? = null,
    cellRenderingMode: CellProductCartRendering = CellProductCartRendering.SHELF,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState ?: rememberLazyListState(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(items = list, key = { productCell: CellProductModel ->
            with(productCell.product) {
                this.itemId ?: this.idProduit
            }
        }) { productCell ->
            CellProduct(
                cellModel = productCell,
                shoppingListAllowed = shoppingListAllowed,
                listener = listener,
                cartRendering = cellRenderingMode,
            )
            ItmDivider()
        }
        if (isAlcoholPresent) {
            item(key = "AlcoholBanner") {
                AlcoholBanner()
                ItmDivider()
            }
        }
    }
}

@Composable
fun ConsumerPromotionProductListScreen(
    modifier: Modifier = Modifier,
    list: List<CellProductModel>,
    shoppingListAllowed: Boolean,
    isAlcoholPresent: Boolean,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listState: LazyListState? = null,
    cellRenderingMode: CellProductCartRendering = CellProductCartRendering.SHELF,
    onClickUsualProduct: () -> Unit = {},
    onClickPromotionShop: () -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState ?: rememberLazyListState(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(items = list, key = { productCell: CellProductModel ->
            with(productCell.product) {
                this.itemId ?: this.idProduit
            }
        }) { productCell ->
            CellProduct(
                cellModel = productCell,
                shoppingListAllowed = shoppingListAllowed,
                listener = listener,
                cartRendering = cellRenderingMode,
            )
            ItmDivider()
        }

        if (isAlcoholPresent) {
            item(key = "AlcoholBanner") {
                AlcoholBanner()
                ItmDivider()
            }
        }
        item {
            ItmFilledButton(
                labelString =
                stringResource(id = R.string.home_bottom_sheet_title_first_button),
                isLarge = true,
                onClick = { onClickPromotionShop() },
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                    .fillMaxWidth(),
            )
        }
        item {
            SecondaryOutlinedButtonBlack(
                label = stringResource(id = R.string.home_bottom_sheet_title_second_button),
                isLarge = true,
                onClick = { onClickUsualProduct() },
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                    .fillMaxWidth(),
            )
        }
    }
}
