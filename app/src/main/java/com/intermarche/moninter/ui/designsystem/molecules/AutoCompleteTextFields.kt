package com.intermarche.moninter.ui.designsystem.molecules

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
import androidx.compose.ui.text.input.ImeAction
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AutoCompleteOutlinedTextField(
    value: String,
    suggestions: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: Any? = null,
    isError: Boolean = false,
    errorMessage: Any? = null,
    imeAction: ImeAction = ImeAction.Done
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        ItmOutlinedTextField(
            label = label,
            value = value,
            onValueChange = onValueChange,
            trailingIcon = {
                if (suggestions.isNotEmpty()) {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            isError = isError,
            errorMessage = errorMessage,
            modifier = Modifier.fillMaxWidth(),
            imeAction = imeAction,
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded && suggestions.isNotEmpty(),
            onDismissRequest = { expanded = false }
        ) {
            suggestions.forEach {
                DropdownMenuItem(onClick = {
                    expanded = false
                    onValueChange(it)
                }) {
                    TextContentMR(it)
                }
            }
        }
    }
}
