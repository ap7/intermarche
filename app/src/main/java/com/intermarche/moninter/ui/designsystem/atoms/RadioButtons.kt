package com.intermarche.moninter.ui.designsystem.atoms

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

/**
 * Implement radio buttons :
 * https://www.figma.com/file/hIX8fTrJ294lVRckJrjPw5/Intermarche%CC%81-Design-System?node-id=5273%3A23420
 */
@Composable
fun radioButtonColors() = RadioButtonDefaults.colors(
    selectedColor = ItmColors.grey900,
    unselectedColor = ItmColors.grey900,
    disabledColor = ItmColors.grey300
)

@Composable
fun ItmRadioButton(
    isSelected: Boolean,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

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
            colors = radioButtonColors(),
            enabled = enabled,
            onClick = null // null recommended for accessibility with screenreaders
        )
        TextContentLR(
            labelString, labelRes, labelAnnotatedString, labelResData,
            color = ItmColors.grey900
        )
    }
}

@Composable
fun ItmOutlinedRadioButton(
    isSelected: Boolean,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (RowScope.() -> Unit)
) {
    Row(
        verticalAlignment = CenterVertically,
        horizontalArrangement = spacedBy(16.dp),
        modifier = modifier
            .border(
                border = BorderStroke(
                    2.dp,
                    if (isSelected) ItmColors.grey900 else ItmColors.grey200
                ),
                shape = RoundedCornerShape(16.dp)
            ).selectable(
                selected = isSelected,
                onClick = onSelected,
                role = Role.RadioButton
            )
            .defaultMinSize(minHeight = 56.dp)
            .padding(16.dp)
    ) {
        RadioButton(
            selected = isSelected,
            colors = radioButtonColors(),
            enabled = enabled,
            onClick = null // null recommended for accessibility with screenreaders
        )
        content()
    }
}

@Composable
fun ItmOutlinedRadioButton(
    isSelected: Boolean,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    ItmOutlinedRadioButton(
        isSelected = isSelected,
        onSelected = onSelected,
        modifier = modifier,
        enabled = enabled
    ) {
        TextContentLR(
            labelString, labelRes, labelAnnotatedString, labelResData,
            color = ItmColors.grey900,
            modifier = Modifier.align(CenterVertically)
        )
    }
}
