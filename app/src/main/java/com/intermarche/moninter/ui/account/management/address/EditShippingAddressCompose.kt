package com.intermarche.moninter.ui.account.management.address

import android.annotation.SuppressLint
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.ui.designsystem.AutoCompleteOutlinedTextField
import com.intermarche.moninter.ui.designsystem.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmSwitch
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.utils.ItmSnackbarHost
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Suppress("LongParameterList")
@Composable
fun EditShippingAddressCompose(
    state: EditShippingAddressUiState,
    snackbarData: Flow<SnackBarComposeDataHolder>,
    onClickBack: () -> Unit,
    onChangeLabel: (String) -> Unit,
    onClickAddressInput: () -> Unit,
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
    state.apply {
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
                    readOnly = true,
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
