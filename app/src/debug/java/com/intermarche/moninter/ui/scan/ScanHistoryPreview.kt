package com.intermarche.moninter.ui.scan

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.product.productcell.listPreviewCells
import com.intermarche.moninter.ui.product.productcell.listenerCell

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
