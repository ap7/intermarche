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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString

val intermarcheFont = FontFamily(
    Font(R.font.intermarche_regular, FontWeight.Normal),
    Font(R.font.intermarche_bold, FontWeight.Bold)
)

val opensansFont = FontFamily(
    Font(R.font.opensans_regular, FontWeight.Normal),
    Font(R.font.opensans_semibold, FontWeight.SemiBold),
    Font(R.font.opensans_bold, FontWeight.Bold)
)

@Composable
fun MonInterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = lightColors(
            primary = ItmColors.red500,
            secondaryVariant = ItmColors.red500,
            error = ItmColors.red600
        ),
        typography = Typography(
            body1 = TextStyle(
                fontFamily = opensansFont,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
            ),

            h2 = TextStyle(
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = ItmColors.grey900
            ),
            h3 = TextStyle(
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),

            h4 = TextStyle(
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            h5 = TextStyle(
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            // Also used in app bar.
            h6 = TextStyle(
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
            button = TextStyle(
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            // Used in TextField Label, when field empty.
            // == ContentLR
            subtitle1 = TextStyle(
                fontFamily = opensansFont,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp, // 150%
            ),
            // Used for label, on top of textFields. ContentSSB
            caption = TextStyle(
                fontFamily = opensansFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        ),
        content = content
    )
}

@Deprecated("Use TextContent* instead")
@Composable
fun BodyText(
    label: Any,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        toAnnotatedString(label),
        style = MaterialTheme.typography.body1,
        textAlign = textAlign,
        overflow = overflow,
        maxLines = maxLines,
        modifier = modifier
    )
}

@Deprecated("Use TextContent* instead")
@Composable
fun Legend(
    label: Any,
    modifier: Modifier = Modifier
) {
    Text(
        toAnnotatedString(label),
        style = MaterialTheme.typography.body1,
        fontSize = 11.sp,
        color = ItmColors.grey400,
        modifier = modifier
    )
}

@Deprecated("Use TextTitle* instead")
@Composable
fun H3(
    label: Any,
    textAlign: TextAlign? = null,
    modifier: Modifier = Modifier
) {
    Text(
        toAnnotatedString(label),
        style = MaterialTheme.typography.h3,
        textAlign = textAlign,
        modifier = modifier
    )
}

@Deprecated("Use TextTitle* instead")
@Composable
fun H4(
    label: Any,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        toAnnotatedString(label),
        style = MaterialTheme.typography.h4,
        textAlign = textAlign,
        overflow = overflow,
        maxLines = maxLines,
        modifier = modifier
    )
}

@Deprecated("Use TextTitle* instead")
@Composable
fun H5(
    label: Any,
    textAlign: TextAlign? = null,
    modifier: Modifier = Modifier
) {
    Text(
        toAnnotatedString(label).toUpperCase(),
        style = MaterialTheme.typography.h5,
        textAlign = textAlign,
        modifier = modifier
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
