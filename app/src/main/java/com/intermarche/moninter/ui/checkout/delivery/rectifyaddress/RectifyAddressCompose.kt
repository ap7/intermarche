package com.intermarche.moninter.ui.checkout.delivery.rectifyaddress

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressInfo
import com.intermarche.moninter.domain.account.address.UserInfo
import com.intermarche.moninter.ui.designsystem.AutoCompleteOutlinedTextField
import com.intermarche.moninter.ui.designsystem.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Composable
fun RectifyAddress(
    viewModel: RectifyAddressViewModel,
) {
    val state = viewModel.state.collectAsStateWithLifecycle()

    state.value?.let {
        RectifyAddress(
            state = it,
            onSelectSuggestion = viewModel::onSelectSuggestion,
            onClickExpandSuggestions = viewModel::onClickExpandSuggestions,
            onSelectSupplement = viewModel::onSelectSupplement,
            onClickCancelRectifyAddress = viewModel::onClickCancelRectifyAddress,
            onClickValidateAddress = viewModel::onClickValidateAddress,
            modifier = Modifier.padding(top = 32.dp),
        )
    }
}

@Composable
fun RectifyAddressDialog(
    viewModel: RectifyAddressViewModel,
) {
    val state = viewModel.state.collectAsStateWithLifecycle()

    state.value?.let {
        ItmDialogCustomContent(onDismissRequest = viewModel::onClickCancelRectifyAddress) {
            RectifyAddress(
                state = it,
                onSelectSuggestion = viewModel::onSelectSuggestion,
                onClickExpandSuggestions = viewModel::onClickExpandSuggestions,
                onSelectSupplement = viewModel::onSelectSupplement,
                onClickCancelRectifyAddress = viewModel::onClickCancelRectifyAddress,
                onClickValidateAddress = viewModel::onClickValidateAddress,
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun RectifyAddress(
    state: RectifyAddressUiState,
    onSelectSuggestion: (AddressAutoComplete?) -> Unit,
    onClickExpandSuggestions: () -> Unit,
    onSelectSupplement: (String?) -> Unit,
    onClickCancelRectifyAddress: () -> Unit,
    onClickValidateAddress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    state.apply {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.padding(horizontal = 24.dp),
        ) {
            TextTitle2(
                labelRes = R.string.delivery_shipping_address_rectification_title,
                color = ItmColors.defaultTextColor,
            )

            OneLineInfoCard(
                labelString = address,
                modifier = Modifier.padding(top = 24.dp),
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
                    onExpandedChange = onClickExpandSuggestions,

                )
            }

            AutoCompleteOutlinedTextField(
                labelRes = R.string.delivery_shipping_address_rectification_supplement,
                suggestions = supplements,
                value = supplement ?: "",
                onValueChange = onSelectSupplement,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )

            ItmFilledButton(
                labelRes = R.string.delivery_shipping_address_rectification_cta,
                onClick = onClickValidateAddress,
                modifier = Modifier.padding(top = 24.dp),
                isLoading = isLoading,
            )

            ItmTextButton(
                labelRes = R.string.cancel,
                onClick = onClickCancelRectifyAddress,
            )
        }
    }
}

@Composable
fun OneLineInfoCard(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = ItmColors.blueGrey,
    ) {
        TextContentMR(
            labelString = labelString,
            labelRes = labelRes,
            labelAnnotatedString = labelAnnotatedString,
            labelResData = labelResData,
            color = ItmColors.defaultTextColor,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
        )
    }
}

@Composable
@Preview
fun RectifyAddressPreview() {
    MonInterTheme {
        RectifyAddress(
            state = stateFixture,
            onSelectSuggestion = {},
            onClickExpandSuggestions = {},
            onSelectSupplement = {},
            onClickCancelRectifyAddress = {},
            onClickValidateAddress = {},
        )
    }
}

private val stateFixture = RectifyAddressUiState(
    isLoading = false,
    invalidAddress = UserAddress(
        label = "Principal",
        isMainAddress = true,
        addressInfo = UserAddressInfo(
            floor = Floor.FLOOR_2,
            zipCode = "75001",
            digiCode = "Digicode",
            hasElevator = true,
            cityName = "Paris",
            adviceForDeliveryMan = "Caution !",
            isFlat = true,
            isGroundFloor = false,
            building = "Bat G1",
            country = Account.Country("FRA", "France"),
            mainAddress = "33 rue du chemin vert",
            postBox = "BP 467",
        ),
        userInfo = UserInfo(
            firstName = "Marcèle",
            lastName = "Michu",
            mobilePhoneNumber = "0600000000",
            homePhoneNumber = "0100000000",
        ),
    ),
    suggestions = emptyList(),
    address = "123 avenue de la Républiquue\n92320 Châtillon",
)
