package com.intermarche.moninter.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.shared.views.product.CellProductModel


@Preview
@Composable
fun PreviewLoading() {
    ScanHistoryCellProductList(
        listProducts =
        null,
        false,
        true,
        previewListener
    )
}

@Preview
@Composable
fun PreviewEmpty() {
    ScanHistoryCellProductList(
        listProducts =
        arrayListOf(),
        false,
        false,
        previewListener
    )
}

@Preview
@Composable
fun PreviewProductTiles() {
    ScanHistoryCellProductList(
        listProducts =
        arrayListOf(
            previewCell1, previewCell2, previewCell3, previewCell4
        ),
        false,
        false,
        previewListener
    )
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
