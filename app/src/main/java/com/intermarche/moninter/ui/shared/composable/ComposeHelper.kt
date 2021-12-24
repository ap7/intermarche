package com.intermarche.moninter.ui.shared.composable

import androidx.annotation.PluralsRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R

val DP_2 = 2.dp
val DP_4 = 4.dp
val DP_8 = 8.dp
val DP_12 = 12.dp
val DP_16 = 16.dp
val DP_24 = 24.dp

val boldIntermarche = FontFamily(Font(R.font.intermarche_bold))
val RegularIntermarche = FontFamily(Font(R.font.intermarche_regular))
val boldOpen = FontFamily(Font(R.font.opensans_bold))
val semiboldOpen = FontFamily(Font(R.font.opensans_semibold))
val RegularOpen = FontFamily(Font(R.font.opensans_regular))

@Composable
fun quantityStringResource(@PluralsRes id: Int, quantity: Int, vararg formatArgs: Any): String {
    return LocalContext.current.resources.getQuantityString(id, quantity, *formatArgs)
}

@Composable
@ReadOnlyComposable
fun toAnnotatedString(label: Any): AnnotatedString {
    return when (label) {
        is Int -> AnnotatedString(stringResource(label))
        is String -> AnnotatedString(label)
        is AnnotatedString -> label
        else -> AnnotatedString(label.toString())
    }
}

@Composable
@ReadOnlyComposable
fun toNullableAnnotatedString(label: Any?): AnnotatedString? {
    return if (label == null) null
    else when (label) {
        is Int -> AnnotatedString(stringResource(label))
        is String -> AnnotatedString(label)
        is AnnotatedString -> label
        else -> AnnotatedString(label.toString())
    }
}

@Composable
@ReadOnlyComposable
fun toContentDescription(label: Any): String {
    return when (label) {
        is Int -> stringResource(label)
        is String -> label
        else -> label.toString()
    }
}
