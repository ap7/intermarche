package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.productcell.previewProduct1
import com.intermarche.moninter.ui.product.productcell.previewProduct2
import com.intermarche.moninter.ui.product.productcell.previewProduct3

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
        isSynced = true,
    ),
    ShoppingCart.Item(
        product = previewProduct2,
        quantityIncrementCount = 2,
        acceptsSubstitution = false,
        isSynced = true,
    ),
    ShoppingCart.Item(
        product = previewProduct3,
        quantityIncrementCount = 1,
        acceptsSubstitution = false,
        isSynced = true,
    ),
)
