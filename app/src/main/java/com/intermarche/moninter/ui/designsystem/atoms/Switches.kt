package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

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
        checkedThumbColor = ItmColors.grey900,
        checkedTrackColor = ItmColors.grey100,
        checkedTrackAlpha = 1f,
        uncheckedThumbColor = ItmColors.grey400,
        uncheckedTrackColor = ItmColors.grey100,
        uncheckedTrackAlpha = 1f,
        disabledCheckedThumbColor = ItmColors.grey50,
        disabledCheckedTrackColor = ItmColors.grey200,
        disabledUncheckedThumbColor = ItmColors.grey50,
        disabledUncheckedTrackColor = ItmColors.grey200
    )

    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = colors
    )
}
