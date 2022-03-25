package com.intermarche.moninter.ui.cart.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@Composable
@Preview
private fun CartFooterLegacyPreview() {
    MonInterTheme {
        CartFooter(
            price = 23.35,
            cartsCount = 2,
            productCount = 5,
            savings = 0.34,
            actionLabel = R.string.validate,
            isLoading = false,
            enabled = true,
            onClick = {},
            showNewLayout = false
        )
    }
}

@Composable
@Preview
private fun CartFooterNewPreview() {
    MonInterTheme {
        CartFooter(
            price = 23.35,
            cartsCount = 2,
            productCount = 5,
            savings = 0.34,
            actionLabel = R.string.validate,
            isLoading = false,
            enabled = true,
            onClick = {},
            showNewLayout = true
        )
    }
}
