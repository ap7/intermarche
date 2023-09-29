package com.intermarche.moninter.ui.account.signup.form

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.FormUiState
import com.intermarche.moninter.ui.account.signup.SignUpBaseScreenCompose
import com.intermarche.moninter.ui.account.signup.StepUiState
import com.intermarche.moninter.ui.account.signup.credentials.FIELD_INPUT_DEBOUNCE_TIME
import com.intermarche.moninter.ui.account.signup.credentials.FormItem
import com.intermarche.moninter.ui.account.signup.form.UiData.SignUpFormInteraction
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

@Composable
fun SignUpFormScreenCompose(
    formUiState: FormUiState,
    stepState: StepUiState,
    onUserAction: (SignUpFormInteraction) -> Unit,
) {
    SignUpBaseScreenCompose(
        stepState = stepState,
        content = {
            Column(verticalArrangement = Arrangement.Absolute.spacedBy(16.dp)) {
                formUiState.formList.forEach {
                    when (val item = it) {
                        is FormItem.AddressItem -> {
                            AddressFieldCompose(formItem = item, onClick = {
                                onUserAction(SignUpFormInteraction.OpenAddressCompletion)
                            })
                        }

                        is FormItem.BirthDateItem -> {
                            BirthDateFieldCompose(formItem = item, onClick = {
                                onUserAction(SignUpFormInteraction.ShowDatePicker)
                            })
                        }

                        is FormItem.FirstNameItem -> {
                            FirstNameFieldCompose(formItem = item, onUserInputChange = {
                                onUserAction(SignUpFormInteraction.OnItemValueChanged(it))
                            })
                        }

                        is FormItem.GenderItem -> {
                            GenderFieldCompose(formItem = item, onItemValueChanged = {
                                onUserAction(SignUpFormInteraction.OnItemValueChanged(it))
                            })
                        }

                        is FormItem.LastNameItem -> {
                            LastNameFieldCompose(formItem = item, onUserInputChange = {
                                onUserAction(SignUpFormInteraction.OnItemValueChanged(it))
                            })
                        }

                        is FormItem.PhoneItem -> {
                            PhoneNumberFieldCompose(formItem = item, onUserInputChange = {
                                onUserAction(SignUpFormInteraction.OnItemValueChanged(it))
                            })
                        }

                        else -> {
                            Unit
                        }
                    }
                }
                TextContentSR(
                    modifier = Modifier.align(Alignment.End),
                    labelRes = R.string.full_form_mandatory_fields,
                )
            }
        },
        onBackPressed = {
            onUserAction(SignUpFormInteraction.OnBackPressed)
        },
        onValidateStep = {
            onUserAction(SignUpFormInteraction.ValidateForm)
        },
    )
}

@OptIn(ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun FirstNameFieldCompose(
    modifier: Modifier = Modifier,
    formItem: FormItem.FirstNameItem,
    onUserInputChange: (FormItem.FirstNameItem) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val autoScroller = remember { BringIntoViewRequester() }
    var isFirstComposition: Boolean by remember { mutableStateOf(true) }
    var itemValue: String by remember { mutableStateOf(formItem.value) }
    LaunchedEffect(key1 = itemValue) {
        snapshotFlow { itemValue }
            .debounce(FIELD_INPUT_DEBOUNCE_TIME)
            .collect {
                if (!isFirstComposition) {
                    onUserInputChange(formItem.copy(value = itemValue))
                }
                isFirstComposition = false
            }
    }
    ItmOutlinedTextField(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(autoScroller)
            .onFocusEvent {
                if (it.isFocused) {
                    scope.launch {
                        autoScroller.bringIntoView()
                    }
                }
            },
        value = itemValue,
        onValueChange = {
            itemValue = it
        },
        labelRes = R.string.full_form_field_firstname,
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next,
        singleLine = true,
        isError = formItem.errorRes != null,
        errorMessageRes = formItem.errorRes,
    )
}

@OptIn(ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun LastNameFieldCompose(
    modifier: Modifier = Modifier,
    formItem: FormItem.LastNameItem,
    onUserInputChange: (FormItem.LastNameItem) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val autoScroller = remember { BringIntoViewRequester() }
    var isFirstComposition: Boolean by remember { mutableStateOf(true) }
    var itemValue: String by remember { mutableStateOf(formItem.value) }
    LaunchedEffect(key1 = itemValue) {
        snapshotFlow { itemValue }
            .debounce(FIELD_INPUT_DEBOUNCE_TIME)
            .collect {
                if (!isFirstComposition) {
                    onUserInputChange(formItem.copy(value = itemValue))
                }
                isFirstComposition = false
            }
    }
    ItmOutlinedTextField(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(autoScroller)
            .onFocusEvent {
                if (it.isFocused) {
                    scope.launch {
                        autoScroller.bringIntoView()
                    }
                }
            },
        value = itemValue,
        onValueChange = {
            itemValue = it
        },
        labelRes = R.string.full_form_field_lastname,
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next,
        singleLine = true,
        isError = formItem.errorRes != null,
        errorMessageRes = formItem.errorRes,
    )
}

@OptIn(ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun PhoneNumberFieldCompose(
    modifier: Modifier = Modifier,
    formItem: FormItem.PhoneItem,
    onUserInputChange: (FormItem.PhoneItem) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val autoScroller = remember { BringIntoViewRequester() }
    var isFirstComposition: Boolean by remember { mutableStateOf(true) }
    var itemValue: String by remember { mutableStateOf(formItem.value) }
    LaunchedEffect(key1 = itemValue) {
        snapshotFlow { itemValue }
            .debounce(FIELD_INPUT_DEBOUNCE_TIME)
            .collect {
                if (!isFirstComposition) {
                    onUserInputChange(formItem.copy(value = itemValue))
                }
                isFirstComposition = false
            }
    }
    ItmOutlinedTextField(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(autoScroller)
            .onFocusEvent {
                if (it.isFocused) {
                    scope.launch {
                        autoScroller.bringIntoView()
                    }
                }
            },
        value = itemValue,
        onValueChange = {
            itemValue = it
        },
        labelRes = R.string.full_form_field_landline_or_mobile_phone,
        keyboardType = KeyboardType.Phone,
        imeAction = ImeAction.Next,
        singleLine = true,
        isError = formItem.errorRes != null,
        errorMessageRes = formItem.errorRes,
    )
}

@Composable
fun BirthDateFieldCompose(
    modifier: Modifier = Modifier,
    formItem: FormItem.BirthDateItem,
    onClick: () -> Unit,
) {
    ItmOutlinedTextField(
        modifier = modifier
            .fillMaxWidth(),
        value = formItem.value,
        onClick = onClick,
        onValueChange = {},
        readOnly = true,
        labelRes = R.string.full_form_field_birthdate,
        singleLine = true,
        isError = formItem.errorRes != null,
        errorMessageRes = formItem.errorRes,
    )
}

@Composable
fun AddressFieldCompose(
    modifier: Modifier = Modifier,
    formItem: FormItem.AddressItem,
    onClick: () -> Unit,
) {
    ItmOutlinedTextField(
        modifier = modifier
            .fillMaxWidth(),
        value = formItem.value,
        onClick = onClick,
        onValueChange = {},
        readOnly = true,
        labelRes = R.string.full_form_field_address,
        maxLines = 3,
        isError = formItem.errorRes != null,
        errorMessageRes = formItem.errorRes,
    )
}

@Composable
fun GenderFieldCompose(
    modifier: Modifier = Modifier,
    formItem: FormItem.GenderItem,
    onItemValueChanged: (FormItem.GenderItem) -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextContentMR(labelRes = R.string.full_form_gender)
            ItmRadioButton(
                isSelected = formItem.value == FormItem.GenderItem.Gender.FEMALE.serverValue,
                labelRes = R.string.full_form_gender_female,
                onSelected = {
                    onItemValueChanged(
                        formItem.copy(
                            value = FormItem.GenderItem.Gender.FEMALE.serverValue,
                        ),
                    )
                },
            )
            ItmRadioButton(
                isSelected = formItem.value == FormItem.GenderItem.Gender.MALE.serverValue,
                labelRes = R.string.full_form_gender_male,
                onSelected = {
                    onItemValueChanged(
                        formItem.copy(
                            value = FormItem.GenderItem.Gender.MALE.serverValue,
                        ),
                    )
                },
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        formItem.errorRes?.let {
            TextContentSR(
                labelRes = it,
                color = ItmColors.errorColor,
            )
        }
    }
}
