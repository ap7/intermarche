package com.intermarche.moninter.ui.account.management.address

import android.annotation.SuppressLint
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.ui.designsystem.AutoCompleteOutlinedTextField
import com.intermarche.moninter.ui.designsystem.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmSwitch
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarSearch
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.utils.ItmSnackbarHost
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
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
    onSelectFloorOption: (Floor?) -> Unit,
    onSelectIsFlat: (Boolean) -> Unit,
    onSelectHasElevator: (Boolean) -> Unit,
    onChangeDigiCode: (String) -> Unit,
    onChangeComment: (String) -> Unit,
    onSelectSupplement: (String?) -> Unit,
    onSelectIsMainAddress: (Boolean) -> Unit,
    onValidate: () -> Unit,
    onDelete: () -> Unit,
    onDismissRetrieveLocation: () -> Unit,
    addressFreeEntryViewModel: AddressFreeEntryViewModel,
) {
    state.apply {
        if (suggestions != null) {
            SearchScreen(
                input = addressInput,
                suggestions = suggestions,
                isLoading = isLoadingSuggestions,
                addressNotFoundError = addressNotFoundError,
                onChangeInput = onAddressChanged,
                onSelectSuggestion = onSelectSuggestion,
                onClickBack = onClickCloseSuggestions,
                addressFreeEntryViewModel = addressFreeEntryViewModel,
                onDismissRetrieveLocation = onDismissRetrieveLocation,
            )
        } else {
            Scaffold(
                topBar = {
                    TopAppBarBack(titleRes = R.string.shipping_addresses_title, onBack = onClickBack)
                },
                snackbarHost = { ItmSnackbarHost(snackbarData) },
                modifier = Modifier.fillMaxSize(),
            ) {
                val focusManager = LocalFocusManager.current
                Column(
                    verticalArrangement = spacedBy(16.dp),
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(it)
                        .padding(16.dp),
                ) {
                    ItmOutlinedTextField(
                        value = label,
                        onValueChange = onChangeLabel,
                        labelRes = R.string.account_address_edit_label,
                        modifier = Modifier.fillMaxWidth(),
                        maxChars = labelMaxLength,
                        isError = labelError,
                        errorMessageRes = R.string.signup_error_field_required,
                        imeAction = ImeAction.Next,
                        keyboardActions = KeyboardActions(onNext = {
                            focusManager.moveFocus(FocusDirection.Next)
                        }),
                    )

                    ItmOutlinedTextField(
                        value = address,
                        onValueChange = { onClickAddressInput() },
                        onClick = onClickAddressInput,
                        labelRes = R.string.account_address_edit_full_address,
                        isError = addressMainErrorMessage != null,
                        errorMessageRes = addressMainErrorMessage,
                        modifier = Modifier.fillMaxWidth(),
                        imeAction = ImeAction.Next,
                        keyboardActions = KeyboardActions(onNext = {
                            focusManager.moveFocus(FocusDirection.Next)
                        }),
                    )

                    AutoCompleteOutlinedTextField(
                        labelRes = R.string.account_address_edit_supplement,
                        suggestions = supplements,
                        value = supplement ?: "",
                        onValueChange = onSelectSupplement,
                        modifier = Modifier.fillMaxWidth(),
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }),
                    )

                    ItmOutlinedTextField(
                        value = country,
                        enabled = false,
                        onValueChange = {},
                        labelRes = R.string.account_address_edit_country,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Column {
                        Row(horizontalArrangement = spacedBy(24.dp)) {
                            ItmRadioButton(
                                isSelected = isFlat == true,
                                labelRes = R.string.account_address_edit_flat,
                                onSelected = { onSelectIsFlat(true) },
                            )
                            ItmRadioButton(
                                isSelected = isFlat == false,
                                labelRes = R.string.account_address_edit_house,
                                onSelected = { onSelectIsFlat(false) },
                            )
                        }
                        if (isFlatError) {
                            TextContentSR(
                                labelRes = R.string.signup_error_field_required,
                                color = ItmColors.errorColor,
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
                            .fillMaxWidth(),
                    )

                    if (!isActiveAddress) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            TextContentLR(
                                labelRes = R.string.account_address_edit_favorite,
                                modifier = Modifier.weight(1f),
                            )
                            ItmSwitch(
                                checked = isMainAddress,
                                onCheckedChange = onSelectIsMainAddress,
                            )
                        }
                    }

                    ItmFilledButton(
                        labelRes = R.string.validate,
                        onClick = onValidate,
                        modifier = Modifier.fillMaxWidth(),
                        isLoading = isLoading,
                    )

                    if (id != null && !isActiveAddress) {
                        ItmTextButton(
                            labelRes = R.string.delete,
                            onClick = onDelete,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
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
    addressNotFoundError: DialogUIState?,
    onChangeInput: (String) -> Unit,
    onSelectSuggestion: (AddressAutoComplete) -> Unit,
    onClickBack: () -> Unit,
    onDismissRetrieveLocation: () -> Unit,
    addressFreeEntryViewModel: AddressFreeEntryViewModel,
) {
    val addressFreeEntryState = addressFreeEntryViewModel.state.collectAsStateWithLifecycle().value

    addressNotFoundError?.let { ItmDialog(error = it) }

    if (addressFreeEntryState != null) {
        AutocompleteErrorScreen(
            state = addressFreeEntryState,
            onChangeMainAddress = addressFreeEntryViewModel::onChangeMainAddress,
            onChangeZipcode = addressFreeEntryViewModel::onChangeZipcode,
            onSelectCity = addressFreeEntryViewModel::onSelectCity,
            onClickValidate = addressFreeEntryViewModel::onClickValidate,
            onToggleCityOptions = addressFreeEntryViewModel::onToggleCityOptions,
            onClickBack = onClickBack,
            onRetryRetrieveLocation = addressFreeEntryViewModel::onClickValidate,
            onDismissRetrieveLocation = onDismissRetrieveLocation,
        )
    } else {
        val focusRequester = remember { FocusRequester() }

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBarSearch(
                onBack = onClickBack,
                value = input,
                onValueChange = onChangeInput,
                hint = R.string.account_address_edit_full_address,
                focusRequester = focusRequester,
                isLoading = isLoading && suggestions.isNotEmpty(),
            )
            LaunchedEffect(Unit) {
                if (input.isEmpty()) {
                    focusRequester.requestFocus()
                }
            }
            when {
                input.isEmpty() -> {}
                suggestions.isEmpty() && isLoading -> ItmLoaderLarge()
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    itemsIndexed(suggestions) { index, (suggestion, label) ->
                        if (index == suggestions.size - 1) {
                            ItmDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                            )
                        }
                        TextContentSR(
                            labelResData = label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSuggestion(suggestion) }
                                .padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutocompleteErrorScreen(
    state: AddressFreeEntryUiState,
    onChangeMainAddress: (String) -> Unit,
    onChangeZipcode: (String) -> Unit,
    onToggleCityOptions: () -> Unit,
    onSelectCity: (String) -> Unit,
    onClickValidate: () -> Unit,
    onClickBack: () -> Unit,
    onRetryRetrieveLocation: () -> Unit,
    onDismissRetrieveLocation: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBarBack(onBack = onClickBack, titleRes = R.string.shipping_addresses_title)
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it),
        ) {
            Column(
                verticalArrangement = spacedBy(16.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                ItmOutlinedTextField(
                    value = state.addressLine,
                    onValueChange = onChangeMainAddress,
                    labelRes = R.string.account_address_edit_main,
                    imeAction = ImeAction.Next,
                    singleLine = true,
                    isError = state.errorAddressLine,
                    errorMessageRes = R.string.signup_error_field_required,
                    modifier = Modifier.fillMaxWidth(),
                )

                ItmOutlinedTextField(
                    value = state.postalCode,
                    onValueChange = onChangeZipcode,
                    labelRes = R.string.account_address_edit_zipcode,
                    imeAction = ImeAction.Next,
                    singleLine = true,
                    isError = state.errorPostalCode,
                    errorMessageRes = R.string.signup_error_field_required,
                    modifier = Modifier.fillMaxWidth(),
                )

                ItmDropdownOutlinedField(
                    options = state.cityOptions,
                    selectedOption = state.city,
                    onSelectOption = onSelectCity,
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.errorCity,
                    labelRes = R.string.account_address_edit_city,
                    errorMessageRes = R.string.signup_error_field_required,
                    onExpandedChange = onToggleCityOptions,
                    isExpanded = state.cityOptionsExpanded,
                )

                ItmFilledButton(
                    labelRes = R.string.validate,
                    onClick = onClickValidate,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (state.hasLocationRetrieveError) {
                ItmDialog(
                    error = DialogUIState(
                        titleString = stringResource(id = R.string.courbe_iso_error_title),
                        messageString = stringResource(id = R.string.courbe_iso_error_message),
                        primaryActionLabelString = stringResource(id = R.string.courbe_iso_primary_action),
                        secondaryActionLabelString = stringResource(id = R.string.courbe_iso_secondary_action),
                        primaryAction = {
                            onClickBack.invoke()
                            onDismissRetrieveLocation.invoke()
                        },
                        secondaryAction = { onRetryRetrieveLocation() },
                    ),
                )
            }
        }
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
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        TextContentLR(
            labelRes = R.string.account_address_edit_elevator,
            modifier = Modifier.weight(1f),
        )
        ItmSwitch(checked = hasElevator, onCheckedChange = onSelectHasElevator)
    }

    Row(
        horizontalArrangement = spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        ItmDropdownOutlinedField(
            options = floorOptions,
            selectedOption = floorSelectedOption,
            onSelectOption = onSelectFloorOption,
            modifier = Modifier.weight(1f),
            isError = floorError,
            errorMessageRes = R.string.signup_error_field_required,
        )

        ItmOutlinedTextField(
            value = digiCode ?: "",
            onValueChange = onChangeDigiCode,
            labelRes = R.string.account_address_edit_digicode,
            helpTextRes = R.string.optional,
            imeAction = ImeAction.Done,
            singleLine = true,
            modifier = Modifier
                .weight(1f),
        )
    }
}
