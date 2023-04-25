package com.intermarche.moninter.ui.gamesDesignSystem

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont

@Composable
fun GamesRewardTitle(value: String) {
    Text(
        value,
        fontFamily = intermarcheFont,
        fontSize = 55.sp,
        color = Color.White,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun GamesRewardSubtitle(value: String) {
    Text(
        value,
        fontFamily = intermarcheFont,
        fontSize = 32.sp,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
    )
}

object GamesCustomColor {
    val gamesBackgroundShade = Color(0x1D, 0x1D, 0x1D, 0x8C)
}
