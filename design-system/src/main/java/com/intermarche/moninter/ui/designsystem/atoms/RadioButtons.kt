package com.intermarche.moninter.ui.designsystem.atoms

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

/**
 * Implement radio buttons :
 * https://www.figma.com/file/hIX8fTrJ294lVRckJrjPw5/Intermarche%CC%81-Design-System?node-id=5273%3A23420
 */
@Composable
fun radioButtonColors() = RadioButtonDefaults.colors(
    selectedColor = ItmColors.positiveColor,
    unselectedColor = ItmColors.defaultTextColor,
    disabledSelectedColor = ItmColors.grey300,
    disabledUnselectedColor = ItmColors.grey300,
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
    enabled: Boolean = true,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(16.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (enabled) {
                    Modifier.selectable(
                        selected = isSelected,
                        onClick = onSelected,
                        role = Role.RadioButton,
                    )
                } else {
                    Modifier
                },
            ),

    ) {
        RadioButton(
            selected = isSelected,
            colors = radioButtonColors(),
            modifier = Modifier.size(24.dp),
            enabled = enabled,
            onClick = null, // null recommended for accessibility with screenreaders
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
fun ItmOutlinedRadioButton(
    isSelected: Boolean,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (RowScope.() -> Unit),
) {
    Row(
        verticalAlignment = CenterVertically,
        horizontalArrangement = spacedBy(16.dp),
        modifier = modifier
            .border(
                border = BorderStroke(
                    2.dp,
                    if (isSelected) ItmColors.defaultTextColor else ItmColors.outline,
                ),
                shape = RoundedCornerShape(16.dp),
            ).selectable(
                selected = isSelected,
                onClick = onSelected,
                role = Role.RadioButton,
            )
            .defaultMinSize(minHeight = 56.dp)
            .padding(16.dp),
    ) {
        RadioButton(
            selected = isSelected,
            colors = radioButtonColors(),
            enabled = enabled,
            onClick = null, // null recommended for accessibility with screenreaders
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
    enabled: Boolean = true,
) {
    ItmOutlinedRadioButton(
        isSelected = isSelected,
        onSelected = onSelected,
        modifier = modifier,
        enabled = enabled,
    ) {
        TextContentLR(
            labelString,
            labelRes,
            labelAnnotatedString,
            labelResData,
            color = ItmColors.defaultTextColor,
            modifier = Modifier.align(CenterVertically),
        )
    }
}

@Preview
@Composable
fun PreviewRadioButton() {
    val isSelected = remember {
        mutableStateOf(false)
    }
    MonInterTheme {
        Column {
            ItmRadioButton(
                isSelected = isSelected.value,
                labelString = "test",
                onSelected = { isSelected.value = !isSelected.value },
            )
            ItmRadioButton(isSelected = true, labelString = "test", onSelected = {})
            ItmRadioButton(
                isSelected = false,
                labelString = "test",
                onSelected = {},
                enabled = false,
            )
        }
    }
}
