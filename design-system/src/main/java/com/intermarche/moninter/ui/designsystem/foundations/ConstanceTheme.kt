package com.intermarche.moninter.ui.designsystem.foundations

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.design_system.R

val intermarcheFont = FontFamily(
    Font(R.font.intermarche_regular, FontWeight.Normal),
    Font(R.font.intermarche_bold, FontWeight.Bold),
    Font(R.font.intermarche_heavy_italic, FontWeight.ExtraBold, FontStyle.Italic),
    Font(R.font.intermarche_heavy, FontWeight.ExtraBold),
)

val opensansFont = FontFamily(
    Font(R.font.opensans_regular, FontWeight.Normal),
    Font(R.font.opensans_semibold, FontWeight.SemiBold),
    Font(R.font.opensans_bold, FontWeight.Bold),
)

val opensansFontCondensed by lazy {
    FontFamily(
        Font(R.font.opensans_condensed_light, FontWeight.Light),
    )
}

val itmThemeColorScheme = lightColorScheme(
    primary = ItmColors.primary,
    secondary = ItmColors.primary,
    onSecondary = ItmColors.white,
    onSecondaryContainer = ItmColors.primary,
    onPrimary = ItmColors.white,
    error = ItmColors.errorColor,
    onError = ItmColors.white,
    inverseSurface = ItmColors.defaultTextColor,
    inverseOnSurface = ItmColors.white,
    inversePrimary = ItmColors.red400,
    surface = ItmColors.white,
    onSurface = ItmColors.defaultTextColor,
    onSurfaceVariant = ItmColors.defaultTextColor,
    outline = ItmColors.outline,
    background = ItmColors.white,
    surfaceTint = ItmColors.white,
    surfaceVariant = ItmColors.white,
)
val itmloyaltyThemeColorScheme =
    itmThemeColorScheme.copy(
        background = ItmColors.loyaltyColor,
        onBackground = ItmColors.white,
        surface = ItmColors.loyaltyColor,
        onSurfaceVariant = ItmColors.white,
    )

val itmThemeTypography = androidx.compose.material3.Typography(
    displayLarge = ItmTextStyles.display,
    displayMedium = ItmTextStyles.title1,
    displaySmall = ItmTextStyles.title2,
    headlineMedium = ItmTextStyles.contentMB,
    headlineSmall = ItmTextStyles.subtitleB,
    headlineLarge = ItmTextStyles.contentLB,
    bodyLarge = ItmTextStyles.contentLR,
    bodyMedium = ItmTextStyles.contentMR,
    labelLarge = TextStyle(
        fontFamily = opensansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = intermarcheFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 19.2.sp,
    ),
    titleMedium = ItmTextStyles.contentLR,
    bodySmall = ItmTextStyles.contentSR,
)

val itmThemeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(16.dp),
)

@Composable
fun MonInterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = itmThemeColorScheme,
        typography = itmThemeTypography,
        content = content,
        shapes = itmThemeShapes,
    )
}

@Composable
fun ItmLoyaltyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = itmloyaltyThemeColorScheme,
        typography = itmThemeTypography,
        content = content,
        shapes = itmThemeShapes,
    )
}
