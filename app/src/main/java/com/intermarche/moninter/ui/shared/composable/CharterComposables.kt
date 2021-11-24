package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query

@Composable
fun MonInterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = lightColors(
            primary = colorResource(R.color.intermarche_red)
            ),
        typography = Typography(
            body1 = TextStyle(
                fontFamily = RegularOpen,
                fontSize = 13.sp,
            ),

            h4 = TextStyle(
                fontFamily = boldOpen,
                fontSize = 13.sp
            ),
            h5 = TextStyle(
                fontFamily = boldOpen,
                fontSize = 11.sp
            ),
            // Also used in app bar.
            h6 = TextStyle(
                fontFamily = boldIntermarche,
                fontSize = 16.sp,
            ),
            button = TextStyle(
                fontFamily = boldOpen,
                fontSize = 13.sp
            )
        ),
        content = content)
}

@Composable
fun BodyText(
    label: Any,
    modifier: Modifier = Modifier
) {
   Text(
       toAnnotatedString(label),
       style = MaterialTheme.typography.body1,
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
       color = colorResource(id = R.color.text_light),
       modifier = modifier
   )
}


@Composable
fun H5(
    label: Any,
    modifier: Modifier = Modifier
) {
    Text(
        toAnnotatedString(label).toUpperCase(),
        style = MaterialTheme.typography.h5,
        modifier = modifier
    )
}

@Composable
@ReadOnlyComposable
fun toAnnotatedString(label: Any): AnnotatedString {
    return when(label) {
        is Int -> AnnotatedString(stringResource(label))
        is String -> AnnotatedString(label)
        is AnnotatedString -> label
        else -> AnnotatedString(label.toString())
    }
}

@Composable
@ReadOnlyComposable
fun toContentDescription(label: Any): String {
    return when(label) {
        is Int -> stringResource(label)
        is String -> label
        else -> label.toString()
    }
}

@Composable
fun PrimaryButton(
    label: Any,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled:Boolean = true,
    contentDesc : String = toContentDescription(label = label)) {
    Button(
        onClick = onClick?: {},
        modifier = modifier,
        enabled = enabled,
        elevation = null) {
        Text(
            toAnnotatedString(label),
             modifier = Modifier.semantics { contentDescription = contentDesc })
    }
}


@Composable
fun SecondaryButton(
    label: Any,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled:Boolean = true,
    contentDesc : String = toContentDescription(label = label)) {
    TextButton(
        modifier = modifier.alpha(if (enabled) 1F else 0.5F),
        onClick = onClick,
        enabled = enabled) {
        Text(toAnnotatedString(label = label),
            modifier = Modifier.semantics { contentDescription = contentDesc })
    }
}

@Composable
fun TopAppBarBack(
    onBack: () -> Unit,
    title: String) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = { Icon(
            painterResource(R.drawable.ic_arrow_back), null,
            modifier = Modifier
                .clickable(onClick = onBack)
                .padding(16.dp)
        )},
        backgroundColor = Color.White)
}



@Composable
fun Chips(label: String, contentDesc: String = label, onClick: (Boolean) -> Unit, state: Query.FilterState) {
    val color = colorResource(id =
    when(state) {
        Query.FilterState.SELECTED -> R.color.red_itm
        Query.FilterState.ENABLED -> R.color.black
        Query.FilterState.DISABLED -> R.color.light_border
    })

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
            fontFamily = boldOpen,
            fontSize = 12.sp,
            color = color,
            modifier = Modifier
                .padding(8.dp)
                .semantics { contentDescription = contentDesc }
        )
    }
}



@Preview
@Composable
private fun display() {
    MonInterTheme {
        Column {
            PrimaryButton(onClick = {}, label = "Primary")
            Spacer(Modifier.height(16.dp))
            SecondaryButton(onClick = {}, label = "Secondary", enabled = false)
            SecondaryButton(onClick = {}, label = "Secondary",enabled = true)
            Spacer(Modifier.height(16.dp))
            TopAppBarBack(onBack = {}, title = "TopAppBarBack")
        }
    }
}
