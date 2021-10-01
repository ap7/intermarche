package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.compose.*
import com.intermarche.moninter.ui.shared.composable.HorizontalLoadingBar
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.RegularIntermarche
import com.intermarche.moninter.ui.shared.composable.boldOpen
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Composable
fun AlternativesActivityProductList(
        viewModel: AlternativesProductViewModel,
        listener: (CellProductActions, CellProductModel) -> Unit
) {
    val loading = viewModel.loading.observeAsState()
    AlternativesCellProductList(
            mainProduct = viewModel.mainProduct,
            listProducts = viewModel.listCellProductsAlternatives,
            isUserConnected = viewModel.isUserSignedIn(),
            loading = loading.value ?: true,
            listener = listener)
}

@Composable
fun AlternativesCellProductList(
        mainProduct: CellProductModel,
        listProducts: List<CellProductModel>,
        isUserConnected: Boolean = false,
        loading: Boolean,
        listener: (CellProductActions, CellProductModel) -> Unit
) {
    MonInterTheme {
    LazyColumn {
        item {
            CellProduct(
                    cellModel = mainProduct,
                    isUserConnected = isUserConnected,
                    listener = listener
            )
        }
        item {
            HeaderAlternatives()
        }
        if (loading) {
            item {
                HorizontalLoadingBar()
            }
        }

        items(listProducts) { product ->
            CellProduct(
                    cellModel = product,
                    isUserConnected = isUserConnected,
                    listener = listener
            )
            Divider(color = colorResource(id = R.color.light_grey))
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
                .border(1.dp, color = colorResource(id = R.color.very_light_grey))
                .background(color = colorResource(id = R.color.light_grey))
    ) {
        Text(
            text = stringResource(id = R.string.alternatives_product_subtitle).uppercase(),
            fontSize = 11.sp,
            fontFamily = boldOpen,
            modifier = Modifier.padding(6.dp)
        )
    }
}

@Preview
@Composable
fun previewComposeAlternates1() {
    AlternativesCellProductList(mainProduct = previewCell1, listProducts = arrayListOf(previewCell1, previewCell2), loading = false, listener = listenerCell)
}

@Preview
@Composable
fun previewComposeAlternates2() {
    AlternativesCellProductList(mainProduct = previewCell1, listProducts = arrayListOf(), loading = true, listener = listenerCell)
}
