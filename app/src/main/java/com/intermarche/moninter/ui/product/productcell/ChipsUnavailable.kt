package com.intermarche.moninter.ui.product.productcell

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Chip
import androidx.compose.material.ChipDefaults
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ChipUnavailable() {
    Chip(
        onClick = { /* Do nothing! */ },
        modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 2.dp, end = 16.dp),
        border = BorderStroke(
            ChipDefaults.OutlinedBorderSize,
            ItmColors.grey200
        ),
        colors = ChipDefaults.chipColors(
            backgroundColor = ItmColors.grey200,
            contentColor = ItmColors.shadeBlack40
        ),
    ) {
        TextContentSB(
            label = "Indisponible",
            color = ItmColors.shadeBlack40
        )
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ChipsUnavailablePreview() {
    ChipUnavailable()
}
