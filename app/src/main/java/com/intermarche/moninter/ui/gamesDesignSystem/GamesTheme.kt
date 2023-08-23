package com.intermarche.moninter.ui.gamesDesignSystem

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.design_system.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont

val alfaSlabFont = FontFamily(
    Font(R.font.alfaslab_regular, FontWeight.Normal),
)

val gamesBackgroundShade = Color(0x1D, 0x1D, 0x1D, 0x8C)
val gamesError = Color(0xB5, 0x00, 0x15)
val gameTextStyle = TextStyle(
    color = Color.White,
    fontSize = 32.sp,
    fontFamily = intermarcheFont,
    fontWeight = FontWeight.ExtraBold,
    textAlign = TextAlign.Center,
    shadow = Shadow(
        color = ItmColors.shadeBlack62,
        offset = Offset(x = 4f, y = 8f),
        blurRadius = 4f,
    ),
)

@Composable
fun GameTextTitle(value: String) {
    Text(value, style = gameTextStyle.copy(fontSize = 55.sp, fontStyle = FontStyle.Italic))
}

@Composable
fun GameTextTitle2(value: String) {
    Text(value, style = gameTextStyle.copy(fontStyle = FontStyle.Italic))
}

@Composable
fun GameTextSubtitle(value: String) {
    Text(value, style = gameTextStyle)
}
