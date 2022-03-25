package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.organisms.HorizontalLoadingBar
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.listPreviewCells
import com.intermarche.moninter.ui.product.productcell.listenerCell
import com.intermarche.moninter.ui.product.productcell.previewCell1
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Composable
fun AlternativesActivityProductList(
    viewModel: AlternativesProductViewModel,
    listenerRetry: () -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit
) {
    val loading = viewModel.loading.observeAsState()
    val mainProduct = viewModel.mainProduct.observeAsState()
    val listProducts = viewModel.listCellProductsAlternatives.observeAsState()
    val error = viewModel.error.observeAsState()

    AlternativesCellProductList(
        mainProduct = mainProduct.value,
        listProducts = listProducts.value,
        isUserConnected = viewModel.isUserSignedIn(),
        loading = loading.value ?: true,
        listenerRetry = listenerRetry,
        listener = listener,
        throwable = error.value
    )
}

@Composable
fun AlternativesCellProductList(
    mainProduct: CellProductModel?,
    listProducts: List<CellProductModel>?,
    isUserConnected: Boolean = false,
    loading: Boolean,
    listenerRetry: () -> Unit,
    listener: (CellProductActions, CellProductModel) -> Unit,
    throwable: Throwable? = null
) {
    MonInterTheme {
        Column(modifier = Modifier.fillMaxHeight()) {
            LazyColumn {
                mainProduct?.let {
                    item {
                        CellProduct(
                            cellModel = it,
                            isUserConnected = isUserConnected,
                            listener = listener
                        )
                    }
                }
                item {
                    HeaderAlternatives()
                }
                if (loading) {
                    item {
                        HorizontalLoadingBar()
                    }
                }

                listProducts?.let {
                    items(listProducts) { product ->
                        CellProduct(
                            cellModel = product,
                            isUserConnected = isUserConnected,
                            listener = listener
                        )
                        Divider(color = ItmColors.grey50)
                    }
                }
            }
            if (!loading && listProducts == null) {
                Column(modifier = Modifier.fillMaxHeight()) {
                    ErrorState(onClickPrimaryAction = listenerRetry, throwable = throwable)
                }
            }
        }
    }
}

@Composable
private fun HeaderAlternatives() {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .border(1.dp, color = ItmColors.grey400)
            .background(color = ItmColors.grey50)
    ) {
        Text(
            text = stringResource(id = R.string.alternatives_product_subtitle),
            fontSize = 11.sp,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(6.dp)
        )
    }
}

@Preview
@Composable
fun previewComposeAlternatesLoading() {
    AlternativesCellProductList(
        mainProduct = previewCell1,
        listProducts = null,
        loading = true,
        listenerRetry = {},
        listener = listenerCell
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
        listener = listenerCell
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
        listener = listenerCell
    )
}

@Preview
@Composable
fun previewComposeAlternatesEmpty() {
    AlternativesCellProductList(
        mainProduct = previewCell1,
        listProducts = arrayListOf(),
        loading = true,
        listenerRetry = {},
        listener = listenerCell
    )
}
