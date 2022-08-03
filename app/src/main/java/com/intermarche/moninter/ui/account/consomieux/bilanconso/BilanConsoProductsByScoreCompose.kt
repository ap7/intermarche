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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.organisms.HorizontalLoadingBar
import com.intermarche.moninter.ui.designsystem.utils.DP_12
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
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
                            shoppingListAllowed = isUserConnected,
                            listener = listener,
                            cartRendering = CellProductCartRendering.ALTERNATIVES_HISTORY
                        )
                        Divider(color = ItmColors.grey50)
                    }
                }
            } else {
                EmptyState(titleRes = R.string.error_unexpected)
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
            .background(ItmColors.grey100)
            .padding(DP_12)
    ) {
        Text(
            text = stringResource(id = R.string.products_by_score_header_explanation),
            color = ItmColors.grey700,
            fontSize = 12.sp,
        )
        Text(
            text = stringResource(id = R.string.products_by_score_explanation_validate),
            color = ItmColors.red500,
            textAlign = TextAlign.End,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    listenerMessage.invoke()
                }
        )
    }
}
