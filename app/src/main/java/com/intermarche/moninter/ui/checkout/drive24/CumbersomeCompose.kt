package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.product.productcell.CellProductReadOnly
import com.intermarche.moninter.ui.product.productcell.previewProduct1
import com.intermarche.moninter.ui.product.productcell.previewProduct2
import com.intermarche.moninter.ui.product.productcell.previewProduct3

@Composable
fun CumbersomeView(
    cumbersomeProducts: List<ShoppingCart.Item>,
    totalProductCount: Int,
    onClickDeleteAll: () -> Unit
) {
    // Use a column instead of a LazyColumn to have appbar_scrolling_view_behavior
    // and we don't expect a lot of product here.
    Column {
        CumbersomeHeader(
            cumbersomeProductsCount = cumbersomeProducts.size,
            totalProductCount = totalProductCount,
            onClickDeleteAll = onClickDeleteAll
        )

        cumbersomeProducts.forEach { cartItem ->
            CellProductReadOnly(item = cartItem)
            Divider(color = ItmColors.grey50)
        }
    }
}

@Composable
private fun CumbersomeHeader(
    cumbersomeProductsCount: Int,
    totalProductCount: Int,
    onClickDeleteAll: () -> Unit
) {
    Column {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp, bottom = 8.dp)
        ) {
            Image(painter = painterResource(R.drawable.img_cumbersome), null)
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.delivery_drive24_cumbersome_recap_description),
                style = MaterialTheme.typography.h4,
                textAlign = TextAlign.Center
            )
            SecondaryButton(
                R.string.delivery_drive24_cumbersome_recap_delete_button,
                onClick = onClickDeleteAll
            )
        }
        Divider(color = ItmColors.grey50)
        Box(
            modifier = Modifier
                .background(color = ItmColors.grey50)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            TextContentSB(
                R.string.delivery_drive24_cumbersome_list_header,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            TextContentSR(
                stringResource(
                    id = R.string.delivery_drive24_cumbersome_list_header_count,
                    cumbersomeProductsCount, totalProductCount
                ),
                color = ItmColors.grey400,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
        Divider(color = ItmColors.grey50)
    }
}

@Preview
@Composable
private fun CumbersomePreview() {
    MonInterTheme {
        CumbersomeView(cartItems, 5) {}
    }
}

// Fixtures
private val cartItems = listOf(
    ShoppingCart.Item(
        product = previewProduct1,
        quantityIncrementCount = 2,
        acceptsSubstitution = false,
        isSynced = true
    ),
    ShoppingCart.Item(
        product = previewProduct2,
        quantityIncrementCount = 2,
        acceptsSubstitution = false,
        isSynced = true
    ),
    ShoppingCart.Item(
        product = previewProduct3,
        quantityIncrementCount = 1,
        acceptsSubstitution = false,
        isSynced = true
    )
)
