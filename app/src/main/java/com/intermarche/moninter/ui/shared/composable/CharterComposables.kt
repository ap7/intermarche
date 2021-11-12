package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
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
fun PrimaryButton(
    label: AnnotatedString,
    onClick: (() -> Unit)?,
    enabled:Boolean = true,
    modifier: Modifier = Modifier,
    contentDesc : String = label.toString()) {
    Button(
        onClick = onClick?: {},
        modifier = modifier,
        enabled = enabled,
        elevation = null) {
        Text(label,
             modifier = Modifier.semantics { contentDescription = contentDesc })
    }
}
@Composable
fun PrimaryButton(
    label: String,
    onClick: (() -> Unit)?,
    enabled:Boolean = true,
    modifier: Modifier = Modifier,
    contentDesc : String = label) {
    PrimaryButton(label = AnnotatedString(label),
            onClick = onClick,
            enabled = enabled,
    modifier = modifier,
    contentDesc = contentDesc)
}

@Composable
fun SecondaryButton(
    label: String,
    onClick: () -> Unit,
    enabled:Boolean = true,
    modifier: Modifier = Modifier) {
    TextButton(
        modifier = modifier.alpha(if (enabled) 1F else 0.5F),
        onClick = onClick,
        enabled = enabled) {
        Text(label)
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
        modifier = Modifier.clickable(
            onClick = {
                onClick.invoke(state == Query.FilterState.ENABLED)
            },
            enabled = state != Query.FilterState.DISABLED)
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
            SecondaryButton(onClick = {}, label = "Secondary",enabled = false)
            SecondaryButton(onClick = {}, label = "Secondary",enabled = true)
            Spacer(Modifier.height(16.dp))
            TopAppBarBack(onBack = {}, title = "TopAppBarBack")
        }
    }
}
