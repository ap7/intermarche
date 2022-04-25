package com.intermarche.moninter.ui.designsystem.utils

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.BuildConfig

val DP_4 = 4.dp
val DP_8 = 8.dp
val DP_12 = 12.dp
val DP_16 = 16.dp
val DP_24 = 24.dp

@Composable
fun quantityStringResourceWithZero(
    @PluralsRes id: Int,
    quantity: Int,
    @StringRes zeroId: Int,
    vararg formatArgs: Any
): String {
    return if (quantity == 0) {
        LocalContext.current.resources.getString(zeroId)
    } else {
        quantityStringResource(id = id, quantity = quantity, *formatArgs)
    }
}

@Composable
fun quantityStringResource(
    @PluralsRes id: Int,
    quantity: Int,
    vararg formatArgs: Any
): String {
    return LocalContext.current.resources.getQuantityString(id, quantity, *formatArgs)
}

@Composable
fun getContentDescriptionForAutomation(
    @StringRes id: Int,
    isActiveForProd: Boolean = false
): String? = if (BuildConfig.DEBUG || isActiveForProd) {
    stringResource(id = id)
} else {
    null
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
fun toNullableString(label: Any?): String? {
    return if (label == null) null
    else when (label) {
        is Int -> stringResource(label)
        is String -> label
        else -> label.toString()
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
