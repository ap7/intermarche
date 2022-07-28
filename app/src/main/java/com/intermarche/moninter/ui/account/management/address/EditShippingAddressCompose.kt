package com.intermarche.moninter.ui.account.management.address

import android.annotation.SuppressLint
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.ui.designsystem.atoms.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmSwitch
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.molecules.AutoCompleteOutlinedTextField
import com.intermarche.moninter.ui.designsystem.molecules.CollectMessagesForGenericSnackbar
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.molecules.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.designsystem.organisms.Loader
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarSearch
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Suppress("LongParameterList")
@Composable
fun EditShippingAddressCompose(
    state: EditShippingAddressUiState,
    snackbarData: Flow<SnackBarComposeDataHolder>,
    onClickBack: () -> Unit,
    onChangeLabel: (String) -> Unit,
    onClickAddressInput: () -> Unit,
    onAddressChanged: (String) -> Unit,
    onSelectSuggestion: (AddressAutoComplete) -> Unit,
    onClickCloseSuggestions: () -> Unit,
    onDismissAddressNotFoundPopup: () -> Unit,
    onChangeAutocompleteErrorMainAddress: (String) -> Unit,
    onChangeAutocompleteErrorZipcode: (String) -> Unit,
    onChangeAutocompleteErrorCity: (String) -> Unit,
    onClickValidateAutocompleteErrorAddress: () -> Unit,
    onSelectFloorOption: (Floor?) -> Unit,
    onSelectIsFlat: (Boolean) -> Unit,
    onSelectHasElevator: (Boolean) -> Unit,
    onChangeDigiCode: (String) -> Unit,
    onChangeComment: (String) -> Unit,
    onSelectSupplement: (String?) -> Unit,
    onSelectIsMainAddress: (Boolean) -> Unit,
    onValidate: () -> Unit,
    onDelete: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val scaffoldState = rememberScaffoldState()
    val bringCommentIntoViewRequester = remember { BringIntoViewRequester() }

    CollectMessagesForGenericSnackbar(snackbarData = snackbarData, scaffoldState = scaffoldState)

    state.apply {
        if (suggestions != null) {
            SearchScreen(
                input = addressInput,
                suggestions = suggestions,
                isLoading = isLoadingSuggestions,
                errorAutocompleteState = errorAutocompleteState,
                showAddressNotFoundPopup = showAddressNotFoundPopup,
                onChangeInput = onAddressChanged,
                onSelectSuggestion = onSelectSuggestion,
                onClickBack = onClickCloseSuggestions,
                onChangeAutocompleteErrorMainAddress = onChangeAutocompleteErrorMainAddress,
                onChangeAutocompleteErrorZipcode = onChangeAutocompleteErrorZipcode,
                onChangeAutocompleteErrorCity = onChangeAutocompleteErrorCity,
                onDismissAddressNotFoundPopup = onDismissAddressNotFoundPopup,
                onClickValidateAutocompleteErrorAddress =
                onClickValidateAutocompleteErrorAddress
            )
        } else Scaffold(
            scaffoldState = scaffoldState,
            topBar = {
                TopAppBarBack(
                    titleRes = R.string.productsfilters_title,
                    onBack = onClickBack
                )
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                verticalArrangement = spacedBy(16.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                ItmOutlinedTextField(
                    value = label,
                    onValueChange = onChangeLabel,
                    labelRes = R.string.account_address_edit_label,
                    modifier = Modifier.fillMaxWidth(),
                    maxChars = labelMaxLength,
                    isError = labelError,
                    errorMessageRes = R.string.signup_error_field_required,
                    imeAction = ImeAction.Next
                )

                ItmOutlinedTextField(
                    value = address,
                    onValueChange = { onClickAddressInput() },
                    onClick = onClickAddressInput,
                    labelRes = R.string.account_address_edit_full_address,
                    isError = addressMainErrorMessage != null,
                    errorMessageRes = addressMainErrorMessage,
                    modifier = Modifier.fillMaxWidth(),
                    imeAction = ImeAction.Next
                )

                AutoCompleteOutlinedTextField(
                    labelRes = R.string.account_address_edit_supplement,
                    suggestions = supplements,
                    value = supplement ?: "",
                    onValueChange = onSelectSupplement,
                    modifier = Modifier.fillMaxWidth(),
                    imeAction = ImeAction.Done
                )

                ItmOutlinedTextField(
                    value = country,
                    enabled = false,
                    onValueChange = {},
                    labelRes = R.string.account_address_edit_country,
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Row(horizontalArrangement = spacedBy(24.dp)) {
                        ItmRadioButton(
                            isSelected = isFlat == true,
                            labelRes = R.string.account_address_edit_flat,
                            onSelected = { onSelectIsFlat(true) }
                        )
                        ItmRadioButton(
                            isSelected = isFlat == false,
                            labelRes = R.string.account_address_edit_house,
                            onSelected = { onSelectIsFlat(false) }
                        )
                    }
                    if (isFlatError) {
                        TextContentSR(
                            labelRes = R.string.signup_error_field_required,
                            color = ItmColors.red600
                        )
                    }
                }

                if (isFlat == true) {
                    FlatFields(
                        hasElevator = hasElevator,
                        floorOptions = floorOptions,
                        floorSelectedOption = floorSelectedOption,
                        floorError = floorError,
                        digiCode = digiCode,
                        onSelectHasElevator = onSelectHasElevator,
                        onSelectFloorOption = onSelectFloorOption,
                        onChangeDigiCode = onChangeDigiCode,
                        scope = scope
                    )
                }

                ItmOutlinedTextField(
                    value = comment ?: "",
                    onValueChange = onChangeComment,
                    labelRes = R.string.account_address_edit_comment_legacy,
                    maxChars = commentMaxLength,
                    helpTextRes = R.string.optional,
                    imeAction = ImeAction.Done,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(bringCommentIntoViewRequester)
                        .onFocusEvent {
                            if (it.isFocused) scope.launch {
                                bringCommentIntoViewRequester.bringIntoView()
                            }
                        }
                )

                if (!isActiveAddress) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextContentLR(
                            labelRes = R.string.account_address_edit_favorite,
                            modifier = Modifier.weight(1f)
                        )
                        ItmSwitch(
                            checked = isMainAddress,
                            onCheckedChange = onSelectIsMainAddress
                        )
                    }
                }

                PrimaryButton(
                    labelRes = R.string.validate,
                    onClick = onValidate,
                    modifier = Modifier.fillMaxWidth(),
                    isLoading = isLoading
                )

                if (id != null && !isActiveAddress) {
                    SecondaryButton(
                        labelRes = R.string.delete,
                        onClick = onDelete,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
fun SearchScreen(
    input: String,
    suggestions: List<Pair<AddressAutoComplete, LabelHolder>>,
    isLoading: Boolean,
    showAddressNotFoundPopup: Boolean,
    errorAutocompleteState: EditShippingAddressUiState.ErrorAutocompleteUiState?,
    onChangeInput: (String) -> Unit,
    onSelectSuggestion: (AddressAutoComplete) -> Unit,
    onClickBack: () -> Unit,
    onDismissAddressNotFoundPopup: () -> Unit,
    onChangeAutocompleteErrorMainAddress: (String) -> Unit,
    onChangeAutocompleteErrorZipcode: (String) -> Unit,
    onChangeAutocompleteErrorCity: (String) -> Unit,
    onClickValidateAutocompleteErrorAddress: () -> Unit,
) {

    if (showAddressNotFoundPopup) {
        AddressNotFoundPopup(
            onClickEditAddress = null,
            onClickDismissPopup = onDismissAddressNotFoundPopup
        )
    }

    val focusRequester = remember { FocusRequester() }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBarSearch(
            onBack = onClickBack,
            value = input,
            onValueChange = onChangeInput,
            hint = R.string.account_address_edit_full_address,
            focusRequester = focusRequester,
            isLoading = isLoading && suggestions.isNotEmpty()
        )
        LaunchedEffect(Unit) {
            if (input.isEmpty()) {
                focusRequester.requestFocus()
            }
        }
        when {
            input.isEmpty() -> {}
            suggestions.isEmpty() && isLoading -> Loader()
            errorAutocompleteState != null -> AutocompleteErrorScreen(
                state = errorAutocompleteState,
                onChangeAutocompleteErrorMainAddress = onChangeAutocompleteErrorMainAddress,
                onChangeAutocompleteErrorZipcode = onChangeAutocompleteErrorZipcode,
                onChangeAutocompleteErrorCity = onChangeAutocompleteErrorCity,
                onClickValidate = onClickValidateAutocompleteErrorAddress
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                itemsIndexed(suggestions) { index, (suggestion, label) ->
                    if (index == suggestions.size - 1) {
                        Divider(
                            color = ItmColors.grey200,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    }
                    TextContentSR(
                        labelResData = label,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSuggestion(suggestion) }
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AutocompleteErrorScreen(
    state: EditShippingAddressUiState.ErrorAutocompleteUiState,
    onChangeAutocompleteErrorMainAddress: (String) -> Unit,
    onChangeAutocompleteErrorZipcode: (String) -> Unit,
    onChangeAutocompleteErrorCity: (String) -> Unit,
    onClickValidate: () -> Unit
) {
    Column(
        verticalArrangement = spacedBy(16.dp),
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ItmOutlinedTextField(
            value = state.addressLine,
            onValueChange = onChangeAutocompleteErrorMainAddress,
            labelRes = R.string.account_address_edit_main,
            imeAction = ImeAction.Next,
            singleLine = true,
            isError = state.errorAddressLine,
            errorMessageRes = R.string.signup_error_field_required,
            modifier = Modifier.fillMaxWidth()
        )

        ItmOutlinedTextField(
            value = state.postalCode,
            onValueChange = onChangeAutocompleteErrorZipcode,
            labelRes = R.string.account_address_edit_zipcode,
            imeAction = ImeAction.Next,
            singleLine = true,
            isError = state.errorPostalCode,
            errorMessageRes = R.string.signup_error_field_required,
            modifier = Modifier.fillMaxWidth()
        )

        ItmOutlinedTextField(
            value = state.city,
            onValueChange = onChangeAutocompleteErrorCity,
            labelRes = R.string.account_address_edit_city,
            imeAction = ImeAction.Done,
            singleLine = true,
            isError = state.errorCity,
            errorMessageRes = R.string.signup_error_field_required,
            modifier = Modifier.fillMaxWidth()
        )

        PrimaryButton(
            labelRes = R.string.validate,
            modifier = Modifier.fillMaxWidth(),
            onClick = onClickValidate
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FlatFields(
    hasElevator: Boolean,
    floorOptions: List<Pair<Floor?, LabelHolder>>,
    floorSelectedOption: Floor?,
    floorError: Boolean,
    digiCode: String?,
    onSelectHasElevator: (Boolean) -> Unit,
    onSelectFloorOption: (Floor?) -> Unit,
    onChangeDigiCode: (String) -> Unit,
    scope: CoroutineScope
) {
    val bringDigiCodeIntoViewRequester = remember { BringIntoViewRequester() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
    ) {
        TextContentLR(
            labelRes = R.string.account_address_edit_elevator,
            modifier = Modifier.weight(1f)
        )
        ItmSwitch(checked = hasElevator, onCheckedChange = onSelectHasElevator)
    }

    Row(
        horizontalArrangement = spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringDigiCodeIntoViewRequester)
    ) {
        ItmDropdownOutlinedField(
            options = floorOptions,
            selectedOption = floorSelectedOption,
            onSelectOption = onSelectFloorOption,
            modifier = Modifier.weight(1f),
            isError = floorError,
            errorMessageRes = R.string.signup_error_field_required
        )

        ItmOutlinedTextField(
            value = digiCode ?: "",
            onValueChange = onChangeDigiCode,
            labelRes = R.string.account_address_edit_digicode,
            helpTextRes = R.string.optional,
            imeAction = ImeAction.Done,
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .onFocusEvent {
                    if (it.isFocused) scope.launch {
                        bringDigiCodeIntoViewRequester.bringIntoView()
                    }
                }
        )
    }
}

@Composable
fun AddressNotFoundPopup(
    onClickEditAddress: (() -> Unit)?,
    onClickDismissPopup: () -> Unit
) {
    ItmDialogCustomContent(
        onDismissRequest = onClickDismissPopup,
        titleRes = R.string.account_address_edit_address_not_found_title,
        primaryActionLabelRes = R.string.account_address_edit_address_not_found_cta,
        primaryAction = onClickEditAddress ?: onClickDismissPopup,
        secondaryActionLabelRes = R.string.cancel,
        secondaryAction = if (onClickEditAddress != null) onClickDismissPopup else null,
        horizontalPadding = 24.dp
    ) {
        Column(
            verticalArrangement = spacedBy(24.dp),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            TextContentMR(
                labelRes = R.string.account_address_edit_address_not_found_desc,
                color = ItmColors.grey900
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ItmColors.green50,
            ) {
                Column(
                    verticalArrangement = spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = spacedBy(8.dp),
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_lightbulb),
                            contentDescription = null,
                            tint = ItmColors.green500,
                        )
                        TextContentMB(
                            labelRes = R.string.account_address_edit_address_not_found_advice,
                            color = ItmColors.green500
                        )
                    }

                    TextContentMR(
                        labelRes = R.string.account_address_edit_address_not_found_neighbor,
                        color = ItmColors.green500
                    )
                }
            }
        }
    }
}
