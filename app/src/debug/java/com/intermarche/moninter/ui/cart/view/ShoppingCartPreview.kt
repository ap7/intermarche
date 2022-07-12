package com.intermarche.moninter.ui.cart.view

import UnavailableItems
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.productcell.previewProduct1

val itemFixture = ShoppingCart.Item(
    product = previewProduct1,
    quantityIncrementCount = 3,
    acceptsSubstitution = true,
    isSynced = true,
    price = 3.99
)

@Preview
@Composable
fun UnavailableCartPreview() {
    MonInterTheme {
        UnavailableItems(
            items = listOf(itemFixture, itemFixture, itemFixture),
            expanded = true,
            onClickDeleteAllUnavailableItems = {},
            onClickExpand = { _ -> },
            listener = { _, _ -> }
        )
    }
}
