package com.intermarche.moninter.ui.designsystem.atoms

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
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString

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

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        ItmOutlinedTextField(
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
