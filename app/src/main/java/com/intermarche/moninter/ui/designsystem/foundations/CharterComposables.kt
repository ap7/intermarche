package com.intermarche.moninter.ui.designsystem.foundations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.Typography
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R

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
}

@Composable
fun ItmTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onClick.invoke() },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (selected) ItmColors.red500 else ItmColors.grey900,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 12.dp, vertical = 12.dp)

        )
    }
}
