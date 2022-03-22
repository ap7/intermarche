package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TopAppBar
import androidx.compose.material.Typography
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.intermarche.moninter.domain.product.search.Query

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
            secondaryVariant = ItmColors.red500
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
            )
        ),
        content = content
    )
}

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
fun PrimaryButton(
    label: Any,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDesc: String = toContentDescription(label = label),
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick ?: {},
        modifier = modifier,
        enabled = enabled,
        elevation = null
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = ItmColors.white,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                toAnnotatedString(label),
                modifier = Modifier.semantics { contentDescription = contentDesc }
            )
        }
    }
}

@Composable
fun SecondaryButton(
    label: Any,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDesc: String = toContentDescription(label = label)
) {
    TextButton(
        modifier = modifier.alpha(if (enabled) 1F else 0.5F),
        onClick = onClick,
        enabled = enabled
    ) {
        Text(
            toAnnotatedString(label = label),
            modifier = Modifier.semantics { contentDescription = contentDesc }
        )
    }
}

@Composable
fun TopAppBarBack(
    onBack: () -> Unit,
    title: String
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            Icon(
                painterResource(R.drawable.ic_arrow_back), null,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(16.dp)
            )
        },
        backgroundColor = ItmColors.white
    )
}

fun Query.FilterState.toColor(switchMode: Boolean = false) =
    when (this) {
        Query.FilterState.SELECTED -> if (switchMode) ItmColors.grey900 else ItmColors.red500
        Query.FilterState.ENABLED -> ItmColors.grey900
        Query.FilterState.DISABLED -> ItmColors.grey100
    }

@Composable
fun Chips(
    label: String,
    contentDesc: String = label,
    onClick: (Boolean) -> Unit,
    state: Query.FilterState
) {
    val color = state.toColor()

    Surface(
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color),
        modifier = Modifier
            .clickable(
                onClick = {
                    onClick.invoke(state == Query.FilterState.ENABLED)
                },
                enabled = state != Query.FilterState.DISABLED
            )
            .height(32.dp)
    ) {
        Text(
            label,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = color,
            modifier = Modifier
                .padding(8.dp)
                .semantics { contentDescription = contentDesc }
        )
    }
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
