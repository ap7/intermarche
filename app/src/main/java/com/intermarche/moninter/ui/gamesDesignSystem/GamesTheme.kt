package com.intermarche.moninter.ui.gamesDesignSystem

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont

val gamesBackgroundShade = Color(0x1D, 0x1D, 0x1D, 0x8C)
val gameTextStyle = TextStyle(
    color = Color.White,
    fontFamily = intermarcheFont,
    fontWeight = FontWeight.ExtraBold,
    textAlign = TextAlign.Center,
    shadow = Shadow(
        color = ItmColors.shadeBlack62,
        offset = Offset(x = 4f, y = 8f),
        blurRadius = 4f
    )
)

@Composable
fun GameTextTitle(value: String) {
    Text(value, fontSize = 55.sp, fontStyle = FontStyle.Italic, style = gameTextStyle)
}

@Composable
fun GameTextTitle2(value: String) {
    Text(value, fontSize = 32.sp, fontStyle = FontStyle.Italic, style = gameTextStyle)
}

@Composable
fun GameTextSubtitle(value: String) {
    Text(value, fontSize = 32.sp, style = gameTextStyle)
}
