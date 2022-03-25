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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import okhttp3.internal.toHexString

object ItmColors {
    // Color
    val red500 = Color(226, 0, 26)
    val grey900 = Color(29, 29, 29)
    val conifer500 = Color(31, 152, 73)
    val purple500 = Color(122, 13, 155)
    val yellow500 = Color(255, 235, 10)
    val green500 = Color(38, 132, 95)
    val orange500 = Color(244, 138, 58)
    val red600 = Color(181, 0, 21)

    // Greys
    val grey100 = Color(235, 235, 235)
    val grey200 = Color(216, 216, 216)
    val grey300 = Color(189, 189, 189)
    val grey400 = Color(153, 153, 153)
    val grey500 = Color(115, 115, 115)
    val grey600 = Color(97, 97, 97)
    val grey700 = Color(75, 75, 75)
    val grey800 = Color(52, 52, 52)

    // Background
    val white = Color(255, 255, 255)
    val blueGrey = Color(240, 242, 246)
    val grey50 = Color(247, 247, 247)
    val conifer100 = Color(210, 234, 219)
    val green50 = Color(233, 243, 239)
    val orange50 = Color(254, 243, 235)
    val red50 = Color(252, 229, 232)

    // Shades
    val shadeWhite75 = Color(1f, 1f, 1f, 0.75f)
    val shadeBlack04 = Color(0f, 0f, 0f, 0.04f)
    val shadeBlack08 = Color(0f, 0f, 0f, 0.08f)
    val shadeBlack14 = Color(0f, 0f, 0f, 0.14f)
    val shadeBlack26 = Color(0f, 0f, 0f, 0.26f)
    val shadeBlack40 = Color(0f, 0f, 0f, 0.40f)
    val shadeBlack55 = Color(0f, 0f, 0f, 0.55f)
    val shadeBlack62 = Color(0f, 0f, 0f, 0.62f)
    val shadeBlack70 = Color(0f, 0f, 0f, 0.70f)
    val shadeBlack80 = Color(0f, 0f, 0f, 0.80f)
    val shadeBlack90 = Color(0f, 0f, 0f, 0.90f)
}

object SmartConsoColors {
    @Composable
    fun redInnitAvoid() = colorResource(id = R.color.red_innit_avoid)
}

object InnitColors {
    val extInnit = Color(22, 100, 29)
}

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
            colors.map { ColorLine(it.second, it.first) }
            greys.map { ColorLine(it.second, it.first) }
            backgrounds.map { ColorLine(it.second, it.first) }
            shades.map { ColorLine(it.second, it.first) }
        }
    }
}
