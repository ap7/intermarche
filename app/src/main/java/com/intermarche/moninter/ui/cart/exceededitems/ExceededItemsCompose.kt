package com.intermarche.moninter.ui.cart.exceededitems

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.cart.CartUiState
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.product.productcell.CellProductExceededQuantities
import com.intermarche.moninter.ui.product.productcell.previewProduct1
import com.intermarche.moninter.ui.product.productcell.previewProduct2
import com.intermarche.moninter.ui.shared.composable.InfoHeader
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.ItmDialogCustomContent
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.intermarcheFont
import com.intermarche.moninter.ui.shared.composable.opensansFont
import com.intermarche.moninter.ui.shared.composable.quantityStringResource
import com.intermarche.moninter.utils.PriceFormatter

@Composable
fun ShoppingCartScreen(
    viewModel: ShoppingCartViewModel
) {
    val state = viewModel.state.collectAsState()

    ExceededItemsScreen(state.value, viewModel::onExceededItemsViewed)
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

@Composable
fun CartFooter(
    price: Double,
    productCount: Int,
    savings: Double?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(56.dp)
            .background(ItmColors.red500)
            .padding(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_cart_white),
            contentDescription = null
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.op_cart_footer_total_price,
                    PriceFormatter.itmPriceFormat(price = price)
                ),
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = quantityStringResource(
                        R.plurals.op_cart_footer_total_products,
                        productCount,
                        productCount
                    ),
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                if (savings != null && savings > 0.0) {
                    Text(
                        text = stringResource(
                            R.string.op_cart_footer_total_economies,
                            PriceFormatter.itmPriceFormat(price = savings)
                        ),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }
        }

        // Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxHeight()
                .clickable { onClick.invoke() }
        ) {
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(color = Color.White)
            )
            Text(
                text = stringResource(R.string.common_continue),
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.padding(start = 12.dp, end = 8.dp)
            )
            Image(
                painter = painterResource(id = R.drawable.ic_next),
                contentDescription = null
            )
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
