package com.intermarche.moninter.ui.designsystem.foundations

import androidx.compose.ui.graphics.Color

/**
 * The charted colors to be used usually in the App.
 * https://www.figma.com/file/hIX8fTrJ294lVRckJrjPw5/Intermarche%CC%81-Design-System?node-id=4977%3A22513
 *
 * Other colors of the Palette may be exceptionally used.
 */
object ItmColors {

    // Semantic designations
    val primary = Palette.red500
    val defaultTextColor = Palette.grey900
    val errorColor = Palette.red600
    val loyaltyColor = Palette.conifer500
    val bundleBenefitColor = Palette.purple500
    val benefitColor = Palette.yellow500
    val positiveColor = Palette.green500
    val warningColor = Palette.orange500
    val warningLightColor = Palette.orange50
    val ratingColor = Palette.yellow900
    val outline = Palette.grey200

    val bluePetrol = Color(27, 78, 92)
    val red400 = Palette.red400

    // Greys
    val grey100 = Palette.grey100
    val grey300 = Palette.grey300
    val grey400 = Palette.grey400
    val grey500 = Palette.grey500
    val grey600 = Palette.grey600
    val grey700 = Palette.grey700
    val grey800 = Palette.grey800
    val grey900 = Palette.grey900

    // Background
    val white = Palette.white
    val blueGrey = Palette.blueGrey
    val grey50 = Palette.grey50
    val conifer100 = Palette.conifer100
    val green50 = Palette.green50
    val orange50 = Palette.orange50
    val red50 = Palette.red50
    val purple50 = Palette.purple50
    val purple500 = Palette.purple500
    val purple400 = Palette.purple400
    val service = Color(252, 243, 226)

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

    // Orange
    val orange500 = Palette.orange500
}

/**
 * Implement Palette of colors of the Design system :
 * https://www.figma.com/file/hIX8fTrJ294lVRckJrjPw5/Intermarche%CC%81-Design-System?node-id=5806%3A25688
 */
internal object Palette {
    val purple900 = Color(41, 0, 54)
    val purple800 = Color(61, 0, 79)
    val purple700 = Color(80, 0, 105)
    val purple600 = Color(100, 0, 130)
    val purple500 = Color(122, 13, 155)
    val purple400 = Color(149, 61, 175)
    val purple300 = Color(175, 110, 195)
    val purple200 = Color(202, 158, 215)
    val purple100 = Color(228, 207, 235)
    val purple50 = Color(242, 231, 245)

    val green900 = Color(0, 56, 34)
    val green800 = Color(7, 82, 53)
    val green700 = Color(20, 107, 73)
    val green600 = Color(22, 120, 82)
    val green500 = Color(38, 132, 95)
    val green400 = Color(81, 157, 127)
    val green300 = Color(125, 181, 159)
    val green200 = Color(168, 206, 191)
    val green100 = Color(212, 230, 223)
    val green50 = Color(233, 243, 239)

    val conifer900 = Color(0, 51, 18)
    val conifer800 = Color(0, 77, 27)
    val conifer700 = Color(0, 102, 35)
    val conifer600 = Color(0, 128, 44)
    val conifer500 = Color(31, 152, 73)
    val conifer400 = Color(76, 173, 109)
    val conifer300 = Color(121, 193, 146)
    val conifer200 = Color(165, 214, 182)
    val conifer100 = Color(210, 234, 219)
    val conifer50 = Color(233, 245, 237)

    val yellow900 = Color(245, 127, 23)
    val yellow800 = Color(249, 168, 37)
    val yellow700 = Color(251, 192, 45)
    val yellow600 = Color(253, 216, 53)
    val yellow500 = Color(255, 235, 10)
    val yellow400 = Color(255, 238, 88)
    val yellow300 = Color(255, 241, 118)
    val yellow200 = Color(255, 245, 157)
    val yellow100 = Color(255, 249, 196)
    val yellow50 = Color(255, 254, 241)

    val orange900 = Color(199, 75, 26)
    val orange800 = Color(194, 52, 0)
    val orange700 = Color(219, 58, 0)
    val orange600 = Color(245, 99, 0)
    val orange500 = Color(244, 138, 58)
    val orange400 = Color(246, 161, 97)
    val orange300 = Color(248, 185, 137)
    val orange200 = Color(251, 208, 176)
    val orange100 = Color(253, 232, 216)
    val orange50 = Color(254, 243, 239)

    val red900 = Color(90, 0, 10)
    val red800 = Color(115, 0, 14)
    val red700 = Color(145, 0, 17)
    val red600 = Color(181, 0, 21)
    val red500 = Color(226, 0, 26)
    val red400 = Color(235, 77, 95)
    val red300 = Color(238, 102, 118)
    val red200 = Color(243, 153, 163)
    val red100 = Color(249, 204, 209)
    val red50 = Color(252, 229, 232)

    val grey900 = Color(29, 29, 29)
    val grey800 = Color(52, 52, 52)
    val grey700 = Color(75, 75, 75)
    val grey600 = Color(97, 97, 97)
    val grey500 = Color(115, 115, 115)
    val grey400 = Color(153, 153, 153)
    val grey300 = Color(189, 189, 189)
    val grey200 = Color(216, 216, 216)
    val grey100 = Color(235, 235, 235)
    val grey50 = Color(247, 247, 247)
    val blueGrey = Color(240, 242, 246)
    val white = Color(255, 255, 255)
}
