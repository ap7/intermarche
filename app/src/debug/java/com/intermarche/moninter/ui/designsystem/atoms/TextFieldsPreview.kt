package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.atoms.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecules.ItmFilledTextField
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField

@Composable
fun PresentFilledTextFields() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.background(color = ItmColors.white)
    ) {
        ItmFilledTextField(
            value = "",
            onValueChange = {},
            label = "Label"
        )

        ItmFilledTextField(
            value = "Hello",
            onValueChange = {},
            label = "Label"
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            isError = true,
            errorMessage = "Error Message"
        )

        ItmFilledTextField(
            value = "Hello",
            onValueChange = {},
            label = "Label",
            isError = true,
            errorMessage = "Error Message"
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            enabled = false
        )

        ItmFilledTextField(
            value = "Hello",
            onValueChange = {},
            label = "Label",
            enabled = false
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            helpText = "Help text"
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            maxChars = 20
        )
    }
}

@Composable
fun PresentOutlinedTextFields() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.background(color = ItmColors.white)
    ) {
        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            label = "Label"
        )

        ItmOutlinedTextField(
            value = "Hello",
            onValueChange = {},
            label = "Label"
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            isError = true,
            errorMessage = "Error Message"
        )

        ItmOutlinedTextField(
            value = "Hello",
            onValueChange = {},
            label = "Label",
            isError = true,
            errorMessage = "Error Message"
        )

        var selectedOption by remember { mutableStateOf(0) }
        ItmDropdownOutlinedField(
            options = listOf(
                0 to "Choix 1",
                1 to "Choix 2",
                2 to "Choix 3"
            ),
            selectedOption = selectedOption,
            onSelectOption = { selectedOption = it },
            label = "Label"
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            enabled = false
        )

        ItmOutlinedTextField(
            value = "Hello",
            onValueChange = {},
            label = "Label",
            enabled = false
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            helpText = "Help text"
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            label = "Label",
            maxChars = 20
        )
    }
}

@Composable
@Preview
fun PreviewOutlinedTextFields() {
    MonInterTheme {
        PresentOutlinedTextFields()
    }
}

@Composable
@Preview
fun PreviewFilledTextFields() {
    MonInterTheme {
        PresentFilledTextFields()
    }
}
