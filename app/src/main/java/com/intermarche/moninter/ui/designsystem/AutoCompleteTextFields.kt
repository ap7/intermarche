package com.intermarche.moninter.ui.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoCompleteOutlinedTextField(
    value: String,
    suggestions: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    isError: Boolean = false,
    errorMessageString: String? = null,
    @StringRes errorMessageRes: Int? = null,
    errorMessageAnnotatedString: AnnotatedString? = null,
    errorMessageResData: LabelHolder? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions? = null,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.focusable(false),
    ) {
        ItmOutlinedTextField(
            labelString = labelString,
            labelRes = labelRes,
            labelAnnotatedString = labelAnnotatedString,
            labelResData = labelResData,
            value = value,
            onValueChange = onValueChange,
            trailingIcon = {
                if (suggestions.isNotEmpty()) {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            isError = isError,
            errorMessageString = errorMessageString,
            errorMessageRes = errorMessageRes,
            errorMessageAnnotatedString = errorMessageAnnotatedString,
            errorMessageResData = errorMessageResData,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .onFocusChanged { focusState ->
                    if (!focusState.hasFocus) {
                        expanded = false
                    }
                },
            imeAction = imeAction,
            singleLine = true,
            keyboardActions = keyboardActions,
        )
        ExposedDropdownMenu(
            expanded = expanded && suggestions.isNotEmpty(),
            onDismissRequest = { expanded = false },
        ) {
            suggestions.forEach {
                DropdownMenuItem(onClick = {
                    expanded = false
                    onValueChange(it)
                }, text = {
                    TextContentMR(it)
                })
            }
        }
    }
}
