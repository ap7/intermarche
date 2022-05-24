package com.intermarche.moninter.ui.account.management.address

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import kotlinx.coroutines.flow.MutableSharedFlow

@Composable
@Preview
fun EditShippingAddressPreview() {
    MonInterTheme {
        EditShippingAddressCompose(
            state = EditShippingAddressUiState(),
            snackbarData = MutableSharedFlow(),
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {}
        )
    }
}
