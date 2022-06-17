package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ExposedDropdownMenuBox
import androidx.compose.material.ExposedDropdownMenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmFilledTextField
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toNullableString

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun <E> ItmDropdownOutlinedField(
    options: List<Pair<E, Any>>,
    selectedOption: E?,
    onSelectOption: (E) -> Unit,
    label: Any? = null,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: Any? = null,
    isExpanded: Boolean = false,
    onClickExpand: (Boolean) -> Unit,
) {
    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = onClickExpand,
        modifier = modifier
    ) {
        ItmOutlinedTextField(
            label = label,
            value = toNullableString(
                label = options.find { it.first == selectedOption }?.second
            ) ?: "",
            readOnly = true,
            onValueChange = {},
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = isExpanded,
                    onIconClick = { onClickExpand(!isExpanded) }
                )
            },
            isError = isError,
            errorMessage = errorMessage,
            modifier = Modifier.fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = isExpanded, onDismissRequest = { onClickExpand(false) }) {
            options.forEach { (key, label) ->
                DropdownMenuItem(onClick = {
                    onSelectOption(key)
                }) {
                    TextContentMR(label)
                }
            }
        }
    }
}

/**
 * ItmDropdownOutlinedField with expand state handled internaly by the component.
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun <E> ItmDropdownOutlinedField(
    options: List<Pair<E, Any>>,
    selectedOption: E?,
    onSelectOption: (E) -> Unit,
    label: Any? = null,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: Any? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    ItmDropdownOutlinedField(
        options = options,
        selectedOption = selectedOption,
        onSelectOption = { expanded = false; onSelectOption(it) },
        label = label,
        modifier = modifier,
        isError = isError,
        errorMessage = errorMessage,
        isExpanded = expanded,
        onClickExpand = { expanded = it }
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun <E> ItmDropdownFilledField(
    options: List<Pair<E, Any>>,
    selectedOption: E?,
    onSelectOption: (E) -> Unit,
    label: Any? = null,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: Any? = null,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        ItmFilledTextField(
            label = label,
            value = toNullableAnnotatedString(
                label = options.find { it.first == selectedOption }?.second
            ).toString(),
            readOnly = true,
            onValueChange = {},
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            isError = isError,
            errorMessage = errorMessage
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (key, label) ->
                DropdownMenuItem(onClick = {
                    expanded = false
                    onSelectOption(key)
                }) {
                    TextContentMR(label)
                }
            }
        }
    }
}
