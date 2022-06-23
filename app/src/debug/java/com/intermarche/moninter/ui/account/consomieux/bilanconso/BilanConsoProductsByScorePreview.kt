package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.product.productcell.listPreviewCells
import com.intermarche.moninter.ui.product.productcell.listenerCell

@Preview
@Composable
fun previewProductScoreLoadingHeader() {
    ProductsByScoreList(true, true, null, true, {}, {}, listener = listenerCell)
}

@Preview
@Composable
fun previewProductScoreLoadingNoHeader() {
    ProductsByScoreList(true, false, null, true, {}, {}, listener = listenerCell)
}

@Preview
@Composable
fun previewProductScoreError() {
    ProductsByScoreList(false, false, null, true, {}, {}, listener = listenerCell)
}

@Preview
@Composable
fun previewProductScoreLoadedProductsHeader() {
    ProductsByScoreList(false, true, listPreviewCells, true, {}, {}, listener = listenerCell)
}

@Preview
@Composable
fun previewProductScoreLoadedProductsNoHeader() {
    ProductsByScoreList(false, false, listPreviewCells, true, {}, {}, listener = listenerCell)
}

@Preview
@Composable
fun previewProductScoreLoadedNoProductsNoHeader() {
    ProductsByScoreList(false, false, arrayListOf(), true, {}, {}, listener = listenerCell)
}

@Preview
@Composable
fun previewProductScoreLoadedNoProductsHeader() {
    ProductsByScoreList(false, true, arrayListOf(), true, {}, {}, listener = listenerCell)
}
