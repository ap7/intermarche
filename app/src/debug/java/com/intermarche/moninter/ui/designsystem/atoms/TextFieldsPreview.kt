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
import com.intermarche.moninter.ui.designsystem.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecules.ItmFilledTextField
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Composable
fun PresentFilledTextFields() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.background(color = ItmColors.white),
    ) {
        ItmFilledTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
        )

        ItmFilledTextField(
            value = "Hello",
            onValueChange = {},
            labelString = "Label",
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            isError = true,
            errorMessageString = "Error Message",
        )

        ItmFilledTextField(
            value = "Hello",
            onValueChange = {},
            labelString = "Label",
            isError = true,
            errorMessageString = "Error Message",
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            enabled = false,
        )

        ItmFilledTextField(
            value = "Hello",
            onValueChange = {},
            labelString = "Label",
            enabled = false,
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            helpTextString = "Help text",
        )

        ItmFilledTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            maxChars = 20,
        )
    }
}

@Composable
fun PresentOutlinedTextFields() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.background(color = ItmColors.white),
    ) {
        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
        )

        ItmOutlinedTextField(
            value = "Hello",
            onValueChange = {},
            labelString = "Label",
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            isError = true,
            errorMessageString = "Error Message",
        )

        ItmOutlinedTextField(
            value = "Hello",
            onValueChange = {},
            labelString = "Label",
            isError = true,
            errorMessageString = "Error Message",
        )

        var selectedOption by remember { mutableStateOf(0) }
        ItmDropdownOutlinedField(
            options = listOf(
                0 to LabelHolder.StringData("Choix 1"),
                1 to LabelHolder.StringData("Choix 2"),
                2 to LabelHolder.StringData("Choix 3"),
            ),
            selectedOption = selectedOption,
            onSelectOption = { selectedOption = it },
            labelString = "Label",
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            enabled = false,
        )

        ItmOutlinedTextField(
            value = "Hello",
            onValueChange = {},
            labelString = "Label",
            enabled = false,
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            helpTextString = "Help text",
        )

        ItmOutlinedTextField(
            value = "",
            onValueChange = {},
            labelString = "Label",
            maxChars = 20,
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
