package com.intermarche.moninter.ui.checkout.delivery

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.ui.account.management.address.AddressNotFoundPopup
import com.intermarche.moninter.ui.designsystem.AutoCompleteOutlinedTextField
import com.intermarche.moninter.ui.designsystem.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateFromModel
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Composable
fun DeliverySlotsShippingView(
    state: DeliverySlotsShippingUiState,
    onClickVerifyAddress: () -> Unit,
    onSelectSuggestion: (AddressAutoComplete?) -> Unit,
    onClickExpandSuggestions: (Boolean) -> Unit,
    onSelectSupplement: (String?) -> Unit,
    onClickCancelRectifyAddress: () -> Unit,
    onClickValidateAddress: () -> Unit,
    onClickEditAddress: () -> Unit,
    onDismissAddressNotFoundPopup: () -> Unit
) {
    when (state.type) {
        DeliverySlotsShippingUiState.Type.LOADING ->
            ItmLoaderLarge()
        DeliverySlotsShippingUiState.Type.EMPTY_STATE ->
            EmptyStateFromModel(
                emptyStateModel = state.emptyStateModel ?: EmptyStateModel(),
                modifier = Modifier.padding(bottom = 48.dp)
            )
        DeliverySlotsShippingUiState.Type.SHOULD_VERIFY ->
            ShouldRectifyAddress(state = state, onClickVerifyAddress = onClickVerifyAddress)
        DeliverySlotsShippingUiState.Type.VERIFY ->
            RectifyAddress(
                state = state,
                onSelectSuggestion = onSelectSuggestion,
                onClickExpandSuggestions = onClickExpandSuggestions,
                onSelectSupplement = onSelectSupplement,
                onClickCancelRectifyAddress = onClickCancelRectifyAddress,
                onClickValidateAddress = onClickValidateAddress,
                onClickEditAddress = onClickEditAddress,
                onDismissAddressNotFoundPopup = onDismissAddressNotFoundPopup
            )
        DeliverySlotsShippingUiState.Type.OK -> Unit
    }
}

@Composable
private fun ShouldRectifyAddress(
    state: DeliverySlotsShippingUiState,
    onClickVerifyAddress: () -> Unit
) {
    state.apply {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            TextTitle2(
                labelRes = R.string.delivery_shipping_address_should_rectify_title,
                color = ItmColors.defaultTextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 32.dp)
            )

            OneLineInfoCard(
                labelString = address,
                modifier = Modifier.padding(top = 24.dp),
                iconRes = R.drawable.ic_location_warning
            )

            ItmFilledButton(
                labelRes = R.string.delivery_shipping_address_should_rectify_cta,
                onClick = onClickVerifyAddress,
                modifier = Modifier.padding(top = 24.dp)
            )

            TextContentSR(
                labelRes = R.string.delivery_shipping_address_should_rectify_subtitle,
                color = ItmColors.grey400
            )
        }
    }
}

@Composable
internal fun RectifyAddress(
    state: DeliverySlotsShippingUiState,
    onSelectSuggestion: (AddressAutoComplete?) -> Unit,
    onClickExpandSuggestions: (Boolean) -> Unit,
    onSelectSupplement: (String?) -> Unit,
    onClickCancelRectifyAddress: () -> Unit,
    onClickValidateAddress: () -> Unit,
    onClickEditAddress: () -> Unit,
    onDismissAddressNotFoundPopup: () -> Unit
) {
    state.apply {
        if (showAddressNotFoundPopup) {
            AddressNotFoundPopup(
                onClickEditAddress = onClickEditAddress,
                onClickDismissPopup = onDismissAddressNotFoundPopup
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            TextTitle2(
                labelRes = R.string.delivery_shipping_address_rectification_title,
                color = ItmColors.defaultTextColor,
                modifier = Modifier.padding(top = 32.dp)
            )

            OneLineInfoCard(
                labelString = address,
                modifier = Modifier.padding(top = 24.dp),
                iconRes = R.drawable.ic_location_warning
            )

            suggestions?.let {
                ItmDropdownOutlinedField(
                    labelRes = R.string.delivery_shipping_address_rectification_full_address,
                    options = suggestions,
                    selectedOption = selectedAddress,
                    onSelectOption = onSelectSuggestion,
                    isError = addressError,
                    errorMessageRes = R.string.signup_error_field_required,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    isExpanded = isSuggestionsExpanded,
                    onClickExpand = onClickExpandSuggestions

                )
            }

            AutoCompleteOutlinedTextField(
                labelRes = R.string.delivery_shipping_address_rectification_supplement,
                suggestions = supplements,
                value = supplement ?: "",
                onValueChange = onSelectSupplement,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )

            ItmFilledButton(
                labelRes = R.string.delivery_shipping_address_rectification_cta,
                onClick = onClickValidateAddress,
                modifier = Modifier.padding(top = 24.dp),
                isLoading = isLoading
            )

            ItmTextButton(
                labelRes = R.string.cancel,
                onClick = onClickCancelRectifyAddress
            )
        }
    }
}

@Composable
private fun OneLineInfoCard(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    iconRes: Int = R.drawable.ic_location_warning,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = ItmColors.orange50
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 16.dp)
        ) {
            Icon(
                painterResource(iconRes),
                contentDescription = null,
                tint = ItmColors.warningColor,
                modifier = Modifier.padding(end = 8.dp)
            )
            TextContentMR(
                labelString = labelString,
                labelRes = labelRes,
                labelAnnotatedString = labelAnnotatedString,
                labelResData = labelResData,
                color = ItmColors.defaultTextColor
            )
        }
    }
}
