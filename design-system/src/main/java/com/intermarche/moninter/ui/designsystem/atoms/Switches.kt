package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

/**
 * Implement Switch of the design system :
 * https://www.figma.com/file/hIX8fTrJ294lVRckJrjPw5/Intermarche%CC%81-Design-System?node-id=5079%3A24663
 *
 */
@Composable
fun ItmSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = SwitchDefaults.colors(
        checkedThumbColor = ItmColors.white,
        checkedTrackColor = ItmColors.positiveColor,
        uncheckedThumbColor = ItmColors.white,
        uncheckedTrackColor = ItmColors.grey400,
        uncheckedBorderColor = ItmColors.outline,
        disabledCheckedThumbColor = ItmColors.grey50,
        disabledCheckedTrackColor = ItmColors.outline,
        disabledCheckedBorderColor = Color.Transparent,
        disabledUncheckedBorderColor = Color.Transparent,
        disabledUncheckedThumbColor = ItmColors.grey50,
        disabledUncheckedTrackColor = ItmColors.outline,
    )

    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
    )
}

@Preview
@Composable
fun ItmSwitchPreview() {
    val isChecked = remember {
        mutableStateOf(false)
    }
    MonInterTheme {
        Column(modifier = Modifier.fillMaxSize(), Arrangement.spacedBy(8.dp)) {
            ItmSwitch(
                onCheckedChange = {
                    isChecked.value = !isChecked.value
                },
                checked = isChecked.value,
            )

            ItmSwitch(
                enabled = false,
                checked = true,
                onCheckedChange = {
                    isChecked.value = !isChecked.value
                },
            )

            ItmSwitch(
                enabled = false,
                checked = false,
                onCheckedChange = {
                    isChecked.value = !isChecked.value
                },
            )
            ItmSwitch(
                enabled = false,
                checked = true,
                onCheckedChange = {
                    isChecked.value = !isChecked.value
                },
            )
        }
    }
}
