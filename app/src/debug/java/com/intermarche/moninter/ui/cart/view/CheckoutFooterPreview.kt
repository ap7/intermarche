package com.intermarche.moninter.ui.cart.view

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@Composable
@Preview
private fun CarFooterHeadPreview() {
    MonInterTheme {
        CartFooterHead(
            price = 23.35,
            isPaymentStep = false,
            actionLabel = R.string.checkout_conflict_validation,
            isLoading = false,
            enabled = true,
            onClick = {},
            isExpanded = false,
            onToggleExpand = {},
        )
    }
}

@Composable
@Preview
private fun CheckoutFooterPreview() {
    MonInterTheme {
        Column {
            CheckoutFooter(
                state = CheckoutFooterUiState(
                    balance = 123.45,
                    total = 105.16,
                    savings = 5.16,

                    shippingCost = 11.90,
                    housingCost = 3.0,
                    volumeCost = 2.0,
                    vouchers = 0.0,
                    discount = -5.00,
                    cashback = -23.0,

                    itemsCount = 41,
                    actionLabelRes = R.string.validate,
                    isLoading = false,
                    enabled = true,
                    onClick = {},
                ),
                isExpanded = true,
                onToggleExpand = {},
                columnScope = this,
            )
        }
    }
}
