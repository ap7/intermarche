package com.intermarche.moninter.ui.cart.recommendation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.cart.view.CheckoutFooter
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.ProductCellViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun CartRecommendationsScreen(
    viewModel: CartRecommendationViewModel,
    itemListener: (actions: CellProductActions, item: ShoppingCart.Item) -> Unit,
    onClickValidate: () -> Unit,
) {
    val state = viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = BottomSheetState(BottomSheetValue.Collapsed),
    )

    BottomSheetScaffold(
        scaffoldState = bottomSheetScaffoldState,
        sheetPeekHeight = 72.dp,
        sheetContent = {
            CheckoutFooter(
                state = state.value.footerUiState.copy(onClick = onClickValidate),
                isExpanded = bottomSheetScaffoldState.bottomSheetState.isExpanded,
                onToggleExpand = { expand ->
                    scope.launch {
                        if (expand) {
                            bottomSheetScaffoldState.bottomSheetState.expand()
                        } else {
                            bottomSheetScaffoldState.bottomSheetState.collapse()
                        }
                    }
                },
                columnScope = this,
            )
        },
        modifier = Modifier
            .fillMaxSize(),
    ) {
        val paddedModifier = Modifier.padding(paddingValues = it)
        LazyColumn(modifier = paddedModifier) {
            items(state.value.products) {
                it.initListener(itemListener)
                CellProduct(it)
                ItmDivider()
            }
        }
    }
}

data class CartRecommendationsUiState(
    val products: List<ProductCellViewModel>,
    val footerUiState: CheckoutFooterUiState,
)
