package com.intermarche.moninter.ui.checkout.delivery

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.delivery.rectifyaddress.OneLineInfoCard
import com.intermarche.moninter.ui.checkout.delivery.rectifyaddress.RectifyAddress
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateFromModel
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel

@Composable
fun DeliverySlotsShippingView(
    viewModel: DeliverySlotsShippingViewModel,
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value

    when (state.type) {
        DeliverySlotsShippingUiState.Type.LOADING ->
            ItmLoaderLarge()
        DeliverySlotsShippingUiState.Type.EMPTY_STATE ->
            EmptyStateFromModel(
                emptyStateModel = state.emptyStateModel ?: EmptyStateModel(),
                modifier = Modifier.padding(bottom = 48.dp),
            )
        DeliverySlotsShippingUiState.Type.SHOULD_VERIFY ->
            ShouldRectifyAddress(
                state = state,
                onClickVerifyAddress = viewModel::onClickVerifyAddress,
            )
        DeliverySlotsShippingUiState.Type.VERIFY ->
            RectifyAddress(viewModel = viewModel.rectifyAddressViewModel)
        DeliverySlotsShippingUiState.Type.OK -> Unit
    }
}

@Composable
private fun ShouldRectifyAddress(
    state: DeliverySlotsShippingUiState,
    onClickVerifyAddress: () -> Unit,
) {
    state.apply {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            TextTitle2(
                labelRes = R.string.delivery_shipping_address_should_rectify_title,
                color = ItmColors.defaultTextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 32.dp),
            )

            OneLineInfoCard(
                labelString = address,
                modifier = Modifier.padding(top = 24.dp),
            )

            ItmFilledButton(
                labelRes = R.string.delivery_shipping_address_should_rectify_cta,
                onClick = onClickVerifyAddress,
                modifier = Modifier.padding(top = 24.dp),
            )

            TextContentSR(
                labelRes = R.string.delivery_shipping_address_should_rectify_subtitle,
                color = ItmColors.grey400,
            )
        }
    }
}

@Composable
@Preview
fun ShouldRectifyAddressPreview() {
    MonInterTheme {
        ShouldRectifyAddress(
            state = DeliverySlotsShippingUiState(
                isLoading = false,
                address = "123 avenue de la Républiquue\n92320 Châtillon",
            ),
            onClickVerifyAddress = {},
        )
    }
}
