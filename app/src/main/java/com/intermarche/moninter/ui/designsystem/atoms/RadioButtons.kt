package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR

@Composable
fun ItmRadioButton(
    isSelected: Boolean,
    label: Any,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val colors = RadioButtonDefaults.colors(
        selectedColor = ItmColors.grey900,
        unselectedColor = ItmColors.grey900,
        disabledColor = ItmColors.grey300
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(16.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .selectable(
                selected = isSelected,
                onClick = onSelected,
                role = Role.RadioButton
            ),
    ) {
        RadioButton(
            selected = isSelected,
            colors = colors,
            enabled = enabled,
            onClick = null // null recommended for accessibility with screenreaders
        )
        TextContentLR(label, color = ItmColors.grey900)
    }
}
