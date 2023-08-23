package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.utils.ChipsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItmFilterChips(
    label: String,
    contentDesc: String = label,
    onClick: (Boolean) -> Unit,
    state: ChipsState,
) {
    FilterChip(
        selected = state.isSelected,
        enabled = state.isEnabled,
        modifier = Modifier.defaultMinSize(minHeight = 32.dp),
        onClick = {
            onClick.invoke(state == ChipsState.ENABLED)
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = ItmColors.white,
            labelColor = ItmColors.defaultTextColor,
            selectedContainerColor = ItmColors.white,
            disabledContainerColor = ItmColors.white,
            disabledLabelColor = ItmColors.grey500,
        ),
        label = {
            Text(
                label,
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = state.toTextColor(),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(8.dp)
                    .wrapContentHeight()
                    .semantics { contentDescription = contentDesc },
            )
        },
        border = FilterChipDefaults.filterChipBorder(
            selectedBorderColor = ItmColors.primary,
            selectedBorderWidth = 2.dp,
            borderColor = ItmColors.outline,
            borderWidth = 1.dp,
            disabledBorderColor = ItmColors.grey500,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItmSuggestionChip(
    state: ChipsState,
    label: String,
    contentDesc: String = label,
    onClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = state.isSelected,
        enabled = state.isEnabled,
        onClick = {
            onClick.invoke(state == ChipsState.ENABLED)
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = ItmColors.white,
            labelColor = ItmColors.defaultTextColor,
            selectedContainerColor = ItmColors.green50,
            disabledContainerColor = ItmColors.outline,
            disabledLabelColor = ItmColors.grey700,
            disabledSelectedContainerColor = ItmColors.white,
            selectedLabelColor = ItmColors.defaultTextColor,
        ),
        label = {
            Text(
                label,
                style = TextStyle(
                    fontFamily = intermarcheFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W400,
                    lineHeight = 16.sp,
                ),
            )
        },
        border = FilterChipDefaults.filterChipBorder(
            disabledBorderColor = Color.Transparent,
            borderColor = ItmColors.outline,
        ),
        modifier = modifier.semantics { contentDescription = contentDesc },
    )
}

fun ChipsState.toTextColor(switchMode: Boolean = false) = when (this) {
    ChipsState.SELECTED -> {
        if (switchMode) ItmColors.defaultTextColor else ItmColors.primary
    }
    ChipsState.DISABLED -> {
        ItmColors.grey100
    }
    else -> {
        ItmColors.defaultTextColor
    }
}

fun ChipsState.toStrokeColor() =
    when (this) {
        ChipsState.SELECTED -> {
            ItmColors.primary
        }
        ChipsState.ENABLED -> {
            ItmColors.outline
        }
        ChipsState.DISABLED -> {
            ItmColors.grey100
        }
    }

@Preview
@Composable
fun PreviewChip() {
    MonInterTheme {
        val stateSuggestions = remember {
            mutableStateOf<ChipsState>(ChipsState.ENABLED)
        }
        val stateFilter = remember {
            mutableStateOf<ChipsState>(ChipsState.ENABLED)
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SuggestionChip")
            ItmSuggestionChip(state = stateSuggestions.value, "Test (12)", onClick = {
                stateSuggestions.value = when (stateSuggestions.value) {
                    ChipsState.ENABLED -> ChipsState.SELECTED
                    ChipsState.DISABLED -> ChipsState.DISABLED
                    ChipsState.SELECTED -> ChipsState.ENABLED
                }
            })

            Text("ItmFilterChips")
            ItmFilterChips(state = stateFilter.value, label = "Test (1242)", onClick = {
                stateFilter.value = when (stateFilter.value) {
                    ChipsState.ENABLED -> ChipsState.SELECTED
                    ChipsState.DISABLED -> ChipsState.DISABLED
                    ChipsState.SELECTED -> ChipsState.ENABLED
                }
            })
        }
    }
}
