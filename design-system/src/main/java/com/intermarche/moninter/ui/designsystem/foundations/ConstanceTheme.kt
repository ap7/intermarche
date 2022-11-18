package com.intermarche.moninter.ui.designsystem.foundations

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.design_system.R

val intermarcheFont = FontFamily(
    Font(R.font.intermarche_regular, FontWeight.Normal),
    Font(R.font.intermarche_bold, FontWeight.Bold)
)

val opensansFont = FontFamily(
    Font(R.font.opensans_regular, FontWeight.Normal),
    Font(R.font.opensans_semibold, FontWeight.SemiBold),
    Font(R.font.opensans_bold, FontWeight.Bold)
)

val opensansFontCondensed by lazy {
    FontFamily(
        Font(R.font.opensans_condensed_light, FontWeight.Light)
    )
}

@Composable
fun MonInterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = ItmColors.red500,
            secondary = ItmColors.red500,
            onSecondary = ItmColors.white,
            onSecondaryContainer = ItmColors.red500,
            onPrimary = ItmColors.white,
            error = ItmColors.red600,
            onError = ItmColors.white,
            inverseSurface = ItmColors.grey900,
            inverseOnSurface = ItmColors.white,
            inversePrimary = ItmColors.red400,
            surface = ItmColors.white,
            onSurface = ItmColors.grey900,
            onSurfaceVariant = ItmColors.grey900,
            outline = ItmColors.grey200,
            background = ItmColors.white,
            surfaceTint = ItmColors.white,
            surfaceVariant = ItmColors.white
        ),
        typography = androidx.compose.material3.Typography(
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
                fontSize = 13.sp
            ),
            titleLarge = TextStyle(
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 19.2.sp
            ),
            titleMedium = ItmTextStyles.contentLR,
            bodySmall = ItmTextStyles.contentSSB
        ),
        content = content,
        shapes = Shapes(small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(16.dp))
    )
}
/*
@Composable
fun MonInterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = lightColors(
            primary = ItmColors.red500,
            secondaryVariant = ItmColors.red500,
            error = ItmColors.red600
        ),
        typography = Typography(
            h1 = ItmTextStyles.display,
            h2 = ItmTextStyles.title1,
            h3 = ItmTextStyles.title2,
            h4 = ItmTextStyles.contentMB,
            h5 = ItmTextStyles.contentSB,

            body1 = ItmTextStyles.contentMR,
            button = TextStyle(
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),

            // Also used in app bar.
            h6 = TextStyle(
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),
            // Used in TextField Label, when field empty.
            subtitle1 = ItmTextStyles.contentLR,
            // Used for label, on top of textFields
            caption = ItmTextStyles.contentSSB
        ),
        content = content
    )
}*/
