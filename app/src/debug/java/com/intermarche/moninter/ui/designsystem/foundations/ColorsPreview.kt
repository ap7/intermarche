package com.intermarche.moninter.ui.designsystem.foundations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import okhttp3.internal.toHexString

@Composable
private fun ColorLine(color: Color, colorName: String) {
    Row(modifier = Modifier.padding(bottom = 8.dp)) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(24.dp)
                .background(color)
        )
        Text(
            color.toArgb().toHexString().uppercase(),
            modifier = Modifier.padding(start = 8.dp)
        )
        Text(
            colorName,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Preview
@Composable
fun PresentColors() {
    val charterSemantic = listOf(
        "stroke (grey200)" to ItmColors.stroke
    )

    val colors = listOf(
        "red500" to ItmColors.red500,
        "grey900" to ItmColors.grey900,
        "conifer500" to ItmColors.conifer500,
        "purple500" to ItmColors.purple500,
        "yellow500" to ItmColors.yellow500,
        "green500" to ItmColors.green500,
        "orage500" to ItmColors.orange500,
        "red600" to ItmColors.red600
    )

    // Greys
    val greys = listOf(
        "grey100" to ItmColors.grey100,
        "grey200" to ItmColors.grey200,
        "grey300" to ItmColors.grey300,
        "grey400" to ItmColors.grey400,
        "grey500" to ItmColors.grey500,
        "grey600" to ItmColors.grey600,
        "grey700" to ItmColors.grey700,
        "grey800" to ItmColors.grey800
    )

    // Background
    val backgrounds = listOf(
        "white" to ItmColors.white,
        "bluegrey" to ItmColors.blueGrey,
        "grey50" to ItmColors.grey50,
        "conifer100" to ItmColors.conifer100,
        "green50" to ItmColors.green50,
        "orange50" to ItmColors.orange50,
        "rd50" to ItmColors.red50
    )

    // Shades
    val shades = listOf(
        "shadeWhite75" to ItmColors.shadeWhite75,
        "shadeBlack04" to ItmColors.shadeBlack04,
        "shadeBlack08" to ItmColors.shadeBlack08,
        "shadeBlack14" to ItmColors.shadeBlack14,
        "shadeBlack26" to ItmColors.shadeBlack26,
        "shadeBlack40" to ItmColors.shadeBlack40,
        "shadeBlack55" to ItmColors.shadeBlack55,
        "shadeBlack62" to ItmColors.shadeBlack62,
        "shadeBlack70" to ItmColors.shadeBlack70,
        "shadeBlack80" to ItmColors.shadeBlack80,
        "shadeBlack90" to ItmColors.shadeBlack90
    )

    MonInterTheme {
        Column() {
            charterSemantic.map { ColorLine(it.second, it.first) }
            colors.map { ColorLine(it.second, it.first) }
            greys.map { ColorLine(it.second, it.first) }
            backgrounds.map { ColorLine(it.second, it.first) }
            shades.map { ColorLine(it.second, it.first) }
        }
    }
}
