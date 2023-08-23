package com.intermarche.moninter.ui.designsystem.foundations

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ItmTextStyles {
    val display = TextStyle(
        fontFamily = intermarcheFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 27.sp, // 120%
    )

    val title1 = TextStyle(
        fontFamily = intermarcheFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp, // 120%
    )

    val title2 = TextStyle(
        fontFamily = intermarcheFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp, // 120%
    )

    val subtitleB = TextStyle(
        fontFamily = intermarcheFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 19.sp,
    )

    val subtitleR = subtitleB.copy(fontWeight = FontWeight.Normal)

    val contentLR = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp, // 150%
    )

    val contentLSB = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp, // 150%
    )

    val contentLB = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp, // 150%
    )

    val contentMR = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp, // 150%
    )

    val contentMSB = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp, // 150%
    )

    val contentMB = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 21.sp, // 150%
    )

    val contentSR = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp, // 150%
    )

    val contentSSB = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 18.sp, // 150%
    )

    val contentSB = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 18.sp, // 150%
    )

    val buttonL = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    )

    val buttonM = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 16.sp,
    )

    val buttonS = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )

    val textStyleHug = TextStyle(
        fontFamily = opensansFont,
        fontSize = 13.sp,
        fontWeight = FontWeight.W400,
        lineHeight = 17.7.sp,
    )

    internal val dsBadgeTextStyle = TextStyle(
        fontFamily = intermarcheFont,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 15.sp,
        color = ItmColors.white,
    )
}
