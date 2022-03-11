package com.intermarche.moninter.ui.cart.exceededitems

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.cart.CartUiState
import com.intermarche.moninter.ui.cart.view.CartFooter
import com.intermarche.moninter.ui.product.productcell.CellProductExceededQuantities
import com.intermarche.moninter.ui.product.productcell.previewProduct1
import com.intermarche.moninter.ui.product.productcell.previewProduct2
import com.intermarche.moninter.ui.shared.composable.InfoHeader
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.ItmDialogCustomContent
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.quantityStringResource

@Composable
fun ShoppingCartScreen(
    state: CartUiState,
    footerAction: () -> Unit,
    onExceededItemsViewed: () -> Unit
) {
    state.apply {
        CartFooter(
            price = totalPrice,
            cartsCount = cartsCount,
            productCount = totalProductsCount,
            savings = savings,
            actionLabel = footerActionLabel,
            isLoading = loading,
            enabled = true,
            onClick = footerAction,
            showNewLayout = showNewLayout
        )

        ExceededItemsScreen(state, onExceededItemsViewed)
    }
}

@Composable
fun ExceededItemsScreen(
    state: CartUiState,
    dismiss: () -> Unit
) {
    if (state.exceededItems.isNotEmpty()) {
        MonInterTheme {
            ItmDialogCustomContent(
                onDismissRequest = dismiss,
                title = quantityStringResource(
                    R.plurals.exceededitems_products_count,
                    state.exceededItems.size,
                    state.exceededItems.size
                ),
                primaryActionLabel = R.string.understood,
                primaryAction = dismiss
            ) {
                ExceededItemsView(exceededItems = state.exceededItems)
            }
        }
    }
}

// 164 =
// other dialog element height : 104dp
// + dialog top and bottom margin : ~60dp
private const val OtherComponentsHeightDp = 164

@Composable
private fun ExceededItemsView(
    exceededItems: List<Product>
) {
    Column(
        modifier = Modifier.heightIn(
            0.dp,
            // Limit height of this view, to give space for Dialog's buttons en margins.
            // available height (no status or navigation bar)
            LocalConfiguration.current.screenHeightDp.minus(OtherComponentsHeightDp).dp
        )
    ) {
        InfoHeader(quantityStringResource(R.plurals.exceededitems_message, exceededItems.size))
        LazyColumn {
            itemsIndexed(exceededItems) { index, product ->
                CellProductExceededQuantities(product = product)
                if (index < exceededItems.lastIndex) {
                    Divider(color = ItmColors.shadeBlack14)
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewExceededItemsScreen() {
    ExceededItemsScreen(
        state = CartUiState(
            exceededItems = listOf(
                previewProduct1.copy(isAvailableInStore = false),
                previewProduct2.copy(isAvailableInStore = false)
            ),
            totalProductsCount = 8,
            totalPrice = 88.88,
            savings = 8.88
        ),
        dismiss = {}
    )
}
