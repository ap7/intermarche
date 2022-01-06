package com.intermarche.moninter.ui.cart.exceededitems

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.product.productcell.CellProductExceededQuantities
import com.intermarche.moninter.ui.product.productcell.previewProduct1
import com.intermarche.moninter.ui.product.productcell.previewProduct2
import com.intermarche.moninter.ui.shared.composable.InfoHeader
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.RegularOpen
import com.intermarche.moninter.ui.shared.composable.TopAppBarBack
import com.intermarche.moninter.ui.shared.composable.boldIntermarche
import com.intermarche.moninter.ui.shared.composable.boldOpen
import com.intermarche.moninter.ui.shared.composable.quantityStringResource
import com.intermarche.moninter.utils.PriceFormatter

@Composable
fun ShoppingCartScreen(
    viewModel: ShoppingCartViewModel
) {
    val state = viewModel.state.collectAsState()

    ExceededItemsScreen(state.value, viewModel::onExceededItemsViewed)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ExceededItemsScreen(
    state: ShoppingCartViewModel.State,
    dismiss: () -> Unit
) {
    if (state.exceededItems.isNotEmpty()) {
        MonInterTheme {
            Dialog(
                onDismissRequest = dismiss,
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    securePolicy = SecureFlagPolicy.Inherit,
                    usePlatformDefaultWidth = false
                )
            ) {
                Scaffold(
                    topBar = {
                        TopAppBarBack(
                            title = stringResource(R.string.productsfilters_title),
                            onBack = dismiss
                        )
                    },
                    bottomBar = {
                        CartFooter(
                            state.totalPrice,
                            state.totalProductsCount,
                            state.savings,
                            dismiss
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                ) { ExceededItemsView(exceededItems = state.exceededItems) }
            }
        }
    }
}

@Composable
private fun ExceededItemsView(
    exceededItems: List<Product>
) {
    Column {
        Text(
            quantityStringResource(
                R.plurals.exceededitems_products_count, exceededItems.size, exceededItems.size
            ),
            fontSize = 12.sp,
            fontFamily = boldOpen,
            color = ItmColors.shadeBlack55,
            modifier = Modifier
                .fillMaxWidth()
                .background(ItmColors.grey50)
                .padding(16.dp)
        )
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ItmColors.shadeBlack14)
        )
        InfoHeader(quantityStringResource(R.plurals.exceededitems_message, exceededItems.size))

        LazyColumn {
            items(exceededItems) { product ->
                CellProductExceededQuantities(product = product)
                Divider(color = ItmColors.shadeBlack14)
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
                fontFamily = boldIntermarche,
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
                    fontFamily = RegularOpen,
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
                        fontFamily = RegularOpen,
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
                fontFamily = boldOpen,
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
        state = ShoppingCartViewModel.State(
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
