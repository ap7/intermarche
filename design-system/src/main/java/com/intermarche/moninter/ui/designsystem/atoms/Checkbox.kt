package com.intermarche.moninter.ui.designsystem.atoms

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Composable
fun ItmCheckBox(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: () -> Unit,
    enabled: Boolean = true,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Absolute.spacedBy(16.dp),
        modifier = modifier.then(
            if (enabled) {
                Modifier.selectable(
                    selected = true,
                    role = Role.Checkbox,
                    onClick = onCheckedChange,
                )
            } else {
                Modifier
            },
        ),
    ) {
        Checkbox(
            checked = checked,
            enabled = enabled,
            colors = CheckboxDefaults.colors(
                checkedColor = ItmColors.positiveColor,
                uncheckedColor = ItmColors.defaultTextColor,
                disabledCheckedColor = ItmColors.grey300,
                disabledUncheckedColor = ItmColors.grey300,
                checkmarkColor = ItmColors.white,
            ),
            onCheckedChange = null,
        )
        TextContentLR(
            labelString,
            labelRes,
            labelAnnotatedString,
            labelResData,
            color = ItmColors.defaultTextColor,
            modifier = Modifier.padding(bottom = 4.dp),
        )
    }
}

@Composable
fun ItmCheckBoxWithClickableText(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onTextClick: () -> Unit,
    enabled: Boolean = true,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Absolute.spacedBy(16.dp),
        modifier = modifier,
    ) {
        Checkbox(
            checked = checked,
            enabled = enabled,
            colors = CheckboxDefaults.colors(
                checkedColor = ItmColors.positiveColor,
                uncheckedColor = ItmColors.defaultTextColor,
                disabledCheckedColor = ItmColors.grey300,
                disabledUncheckedColor = ItmColors.grey300,
                checkmarkColor = ItmColors.white,
            ),
            onCheckedChange = onCheckedChange,
        )
        TextContentMR(
            labelString,
            labelRes,
            labelAnnotatedString,
            labelResData,
            color = ItmColors.defaultTextColor,
            modifier = Modifier.padding(bottom = 4.dp)
                .clickable {
                    onTextClick()
                },
        )
    }
}

@Preview
@Composable
fun PreviewCheckBox() {
    MonInterTheme {
        val isChecked = remember {
            mutableStateOf(false)
        }
        Column {
            ItmCheckBox(checked = isChecked.value, labelString = "Test", onCheckedChange = {
                isChecked.value = !isChecked.value
            })

            ItmCheckBox(checked = false, labelString = "Test disabled", onCheckedChange = {
            }, enabled = false)
        }
    }
}
