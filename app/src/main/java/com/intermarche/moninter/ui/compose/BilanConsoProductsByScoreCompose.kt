package com.intermarche.moninter.ui.compose

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.consomieux.bilanconso.BilanConsoProductByScoreViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.DP_12
import com.intermarche.moninter.utils.boldOpen

interface ProductsByScoreCellProductListener : CellProductActionListener {
    fun onUnderstoodMessage()
}

@Composable
fun ProductsByScoreActivityList(
        viewmodel: BilanConsoProductByScoreViewModel,
        listener: ProductsByScoreCellProductListener) {

    val loadingState = viewmodel.loading.observeAsState()
    val displayHeaderState = viewmodel.displayHeader.observeAsState()
    val listProductsState = viewmodel.listCellProductsByScore.observeAsState()

    ProductsByScoreList(
            loadingState.value ?: true,
            displayHeaderState.value ?: false,
            listProductsState.value,
            viewmodel.isUserSignedIn(),
            listener)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductsByScoreList(loading: Boolean, displayHeader: Boolean, listProducts: List<CellProductModel>?, isUserConnected: Boolean, listener: ProductsByScoreCellProductListener) {
    if (loading) {
        LoadingProductList(loading)
    }

    listProducts?.let {
        if (it.isNotEmpty()) {
            LazyColumn {
                if (displayHeader) {
                    stickyHeader {
                        CreateProductsByScoreHeader(listener)
                    }
                }
                items(listProducts) { product ->
                    CellProduct(
                            cellModel = product,
                            isUserConnected = isUserConnected,
                            listener = listener,
                            cartRendering = CellProductCartRendering.ALTERNATIVES_HISTORY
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
fun CreateProductsByScoreHeader(
        listener: ProductsByScoreCellProductListener
) {
    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .background(colorResource(id = R.color.background_grey))
                    .padding(DP_12)
    ) {
        Text(
                text = stringResource(id = R.string.products_by_score_header_explanation),
                fontFamily = boldOpen,
                color = colorResource(id = R.color.intermarche_grey),
                fontSize = 12.sp,
        )
        Text(
                text = stringResource(id = R.string.products_by_score_explanation_validate),
                color = colorResource(id = R.color.intermarche_basket_red),
                textAlign = TextAlign.End,
                fontFamily = boldOpen,
                fontSize = 14.sp,
                modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            listener.onUnderstoodMessage()
                        }
        )
    }
}

@Preview
@Composable
fun previewProductScoreLoadingHeader() {
    ProductsByScoreList(true, true, null, true,  listener = previewProductScoreListener)
}

@Preview
@Composable
fun previewProductScoreLoadingNoHeader() {
    ProductsByScoreList(true, false, null, true,  listener = previewProductScoreListener)
}

@Preview
@Composable
fun previewProductScoreLoadedProductsHeader() {
    ProductsByScoreList(false, true, arrayListOf(previewCell1, previewCell2, previewCell3, previewCell4), true,  listener = previewProductScoreListener)
}

@Preview
@Composable
fun previewProductScoreLoadedProductsNoHeader() {
    ProductsByScoreList(false, false, arrayListOf(previewCell1, previewCell2, previewCell3, previewCell4), true,  listener = previewProductScoreListener)
}

@Preview
@Composable
fun previewProductScoreLoadedNoProductsNoHeader() {
    ProductsByScoreList(false, false, arrayListOf(), true,  listener = previewProductScoreListener)
}

@Preview
@Composable
fun previewProductScoreLoadedNoProductsHeader() {
    ProductsByScoreList(false, true, arrayListOf(), true,  listener = previewProductScoreListener)
}

val previewProductScoreListener = object : ProductsByScoreCellProductListener {
    override fun onUnderstoodMessage() {}
    override fun onTileClicked(cellProductModel: CellProductModel) {}
    override fun onRetry() {}
    override fun onShoppingListClicked(cellProductModel: CellProductModel) {}
    override fun onAddToCartClicked(cellProductModel: CellProductModel) {}
    override fun onAddToCartQuantityClicked(cellProductModel: CellProductModel) {}
    override fun onAlternativesClicked(cellProductModel: CellProductModel) {}
}
