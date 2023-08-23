package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.product.productcell.listPreviewCells
import com.intermarche.moninter.ui.product.productcell.listenerCell
import com.intermarche.moninter.ui.product.productcell.previewCell1

@Preview
@Composable
fun previewComposeAlternatesLoading() {
    AlternativesCellProductList(
        mainProduct = previewCell1,
        listProducts = null,
        loading = true,
        listenerRetry = {},
        listener = listenerCell,
    )
}

@Preview
@Composable
fun previewComposeAlternatesError() {
    AlternativesCellProductList(
        mainProduct = previewCell1,
        listProducts = null,
        loading = false,
        listenerRetry = {},
        listener = listenerCell,
    )
}

@Preview
@Composable
fun previewComposeAlternatesLoaded() {
    AlternativesCellProductList(
        mainProduct = previewCell1,
        listProducts = listPreviewCells,
        loading = false,
        listenerRetry = {},
        listener = listenerCell,
    )
}

@Preview
@Composable
fun previewComposeAlternatesEmpty() {
    AlternativesCellProductList(
        mainProduct = previewCell1,
        listProducts = arrayListOf(),
        loading = false,
        listenerRetry = {},
        listener = listenerCell,
    )
}
