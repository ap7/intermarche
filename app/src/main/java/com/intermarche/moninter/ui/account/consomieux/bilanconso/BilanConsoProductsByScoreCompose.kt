package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.compose.CellProduct
import com.intermarche.moninter.ui.compose.CellProductActions
import com.intermarche.moninter.ui.compose.CellProductCartRendering
import com.intermarche.moninter.ui.compose.listPreviewCells
import com.intermarche.moninter.ui.compose.listenerCell
import com.intermarche.moninter.ui.shared.composable.DP_12
import com.intermarche.moninter.ui.shared.composable.EmptyState
import com.intermarche.moninter.ui.shared.composable.ErrorState
import com.intermarche.moninter.ui.shared.composable.HorizontalLoadingBar
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.boldOpen
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Composable
fun ProductsByScoreActivityList(
    viewmodel: BilanConsoProductByScoreViewModel,
    listenerMessage: () -> Unit,
    listenerRetry: () -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit
) {

    val loadingState = viewmodel.loading.observeAsState()
    val displayHeaderState = viewmodel.displayHeader.observeAsState()
    val listProductsState = viewmodel.listCellProductsByScore.observeAsState()
    val error = viewmodel.error.observeAsState()

    ProductsByScoreList(
        loadingState.value ?: true,
        displayHeaderState.value ?: false,
        listProductsState.value,
        viewmodel.isUserSignedIn(),
        listenerMessage,
        listenerRetry,
        listener,
        error.value
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductsByScoreList(
    loading: Boolean,
    displayHeader: Boolean,
    listProducts: List<CellProductModel>?,
    isUserConnected: Boolean,
    listenerMessage: () -> Unit,
    listenerRetry: () -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit,
    throwable: Throwable? = null
) {
    MonInterTheme {
        if (loading) {
            HorizontalLoadingBar()
        }

        listProducts?.let {
            if (it.isNotEmpty()) {
                LazyColumn {
                    if (displayHeader) {
                        stickyHeader {
                            CreateProductsByScoreHeader(listenerMessage)
                        }
                    }
                    items(listProducts) { product ->
                        CellProduct(
                            cellModel = product,
                            isUserConnected = isUserConnected,
                            listener = listener,
                            cartRendering = CellProductCartRendering.ALTERNATIVES_HISTORY,
                            showPromos = false
                        )
                        Divider(color = colorResource(id = R.color.light_grey))
                    }
                }
            } else {
                EmptyState()
            }
        } ?: kotlin.run {
            if (!loading) {
                ErrorState(onClickPrimaryAction = listenerRetry, throwable = throwable)
            }
        }
    }
}

@Composable
fun CreateProductsByScoreHeader(
    listenerMessage: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(id = R.color.background_grey))
            .padding(DP_12)
    ) {
        Text(
            text = stringResource(id = R.string.products_by_score_header_explanation),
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
                    listenerMessage.invoke()
                }
        )
    }
}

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
