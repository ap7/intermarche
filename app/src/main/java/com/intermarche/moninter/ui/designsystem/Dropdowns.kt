package com.intermarche.moninter.ui.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmFilledTextField
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toNullableString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <E> ItmDropdownOutlinedField(
    options: List<Pair<E, LabelHolder>>,
    selectedOption: E?,
    onSelectOption: (E) -> Unit,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessageString: String? = null,
    @StringRes errorMessageRes: Int? = null,
    errorMessageAnnotatedString: AnnotatedString? = null,
    errorMessageResData: LabelHolder? = null,
    isExpanded: Boolean = false,
    onExpandedChange: () -> Unit,
) {
    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = {
            onExpandedChange()
        },
        modifier = modifier,
    ) {
        ItmOutlinedTextField(
            labelString = labelString,
            labelRes = labelRes,
            labelAnnotatedString = labelAnnotatedString,
            labelResData = labelResData,
            value = toNullableString(
                labelResData = options.find { it.first == selectedOption }?.second,
            ) ?: "",
            readOnly = true,
            onValueChange = {},
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = isExpanded,
                )
            },

            isError = isError,
            errorMessageString = errorMessageString,
            errorMessageRes = errorMessageRes,
            errorMessageAnnotatedString = errorMessageAnnotatedString,
            errorMessageResData = errorMessageResData,
            modifier = Modifier.fillMaxWidth()
                .menuAnchor(),
        )
        ExposedDropdownMenu(expanded = isExpanded, onDismissRequest = { onExpandedChange() }) {
            options.forEach { (key, label) ->
                DropdownMenuItem(onClick = {
                    onSelectOption(key)
                }, text = { TextContentMR(labelResData = label) })
            }
        }
    }
}

/**
 * ItmDropdownOutlinedField with expand state handled internaly by the component.
 */
@Composable
fun <E> ItmDropdownOutlinedField(
    options: List<Pair<E, LabelHolder>>,
    selectedOption: E?,
    onSelectOption: (E) -> Unit,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessageString: String? = null,
    @StringRes errorMessageRes: Int? = null,
    errorMessageAnnotatedString: AnnotatedString? = null,
    errorMessageResData: LabelHolder? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    ItmDropdownOutlinedField(
        options = options,
        selectedOption = selectedOption,
        onSelectOption = {
            expanded = false
            onSelectOption(it)
        },
        labelString = labelString,
        labelRes = labelRes,
        labelAnnotatedString = labelAnnotatedString,
        labelResData = labelResData,
        modifier = modifier,
        isError = isError,
        errorMessageString = errorMessageString,
        errorMessageRes = errorMessageRes,
        errorMessageAnnotatedString = errorMessageAnnotatedString,
        errorMessageResData = errorMessageResData,
        isExpanded = expanded,
        onExpandedChange = { expanded = !expanded },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <E> ItmDropdownFilledField(
    options: List<Pair<E, LabelHolder>>,
    selectedOption: E?,
    onSelectOption: (E) -> Unit,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessageString: String? = null,
    @StringRes errorMessageRes: Int? = null,
    errorMessageAnnotatedString: AnnotatedString? = null,
    errorMessageResData: LabelHolder? = null,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier,
    ) {
        ItmFilledTextField(
            labelString = labelString,
            labelRes = labelRes,
            labelAnnotatedString = labelAnnotatedString,
            labelResData = labelResData,
            value = toNullableAnnotatedString(
                labelResData = options.find { it.first == selectedOption }?.second,
            ).toString(),
            readOnly = true,
            onValueChange = {},
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            isError = isError,
            errorMessageString = errorMessageString,
            errorMessageRes = errorMessageRes,
            errorMessageAnnotatedString = errorMessageAnnotatedString,
            errorMessageResData = errorMessageResData,
            modifier = Modifier.menuAnchor(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (key, label) ->
                DropdownMenuItem(onClick = {
                    expanded = false
                    onSelectOption(key)
                }, text = {
                    TextContentMR(labelResData = label)
                })
            }
        }
    }
}
