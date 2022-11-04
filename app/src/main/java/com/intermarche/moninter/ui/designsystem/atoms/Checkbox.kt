package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

@Composable
fun ItmCheckBox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Checkbox(
        checked = checked,
        colors = CheckboxDefaults.colors(ItmColors.grey900),
        onCheckedChange = {
            onCheckedChange?.invoke(it)
        },
        enabled = enabled,
        modifier = modifier
    )
}
