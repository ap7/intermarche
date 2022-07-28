package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

fun Query.FilterState.toStrokeColor() =
    when (this) {
        Query.FilterState.SELECTED -> {
            ItmColors.red500
        }
        Query.FilterState.ENABLED -> {
            ItmColors.grey200
        }
        Query.FilterState.DISABLED -> {
            ItmColors.grey100
        }
    }

fun Query.FilterState.toTextColor(switchMode: Boolean = false) = when (this) {
    Query.FilterState.SELECTED -> {
        if (switchMode) ItmColors.grey900 else ItmColors.red500
    }
    Query.FilterState.DISABLED -> {
        ItmColors.grey100
    }
    else -> {
        ItmColors.grey900
    }
}

@Composable
fun Chips(
    label: String,
    contentDesc: String = label,
    onClick: (Boolean) -> Unit,
    state: Query.FilterState
) {
    val strokeColor = state.toStrokeColor()
    val strokeWidth = if (state == Query.FilterState.SELECTED) {
        2.dp
    } else 1.dp
    Surface(
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(strokeWidth, color = strokeColor),
        modifier = Modifier
            .clickable(
                onClick = {
                    onClick.invoke(state == Query.FilterState.ENABLED)
                },
                enabled = state != Query.FilterState.DISABLED
            )
            .height(36.dp)
    ) {
        Text(
            label,
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = state.toTextColor(),
            textAlign = TextAlign.Center,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(8.dp)
                .wrapContentHeight()
                .semantics { contentDescription = contentDesc }
        )
    }
}

@Composable
fun NewFeatureCompose(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                ItmColors.red500,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(id = R.string.new_feature_section_title),
            fontSize = 13.sp,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            color = ItmColors.white
        )
    }
}
