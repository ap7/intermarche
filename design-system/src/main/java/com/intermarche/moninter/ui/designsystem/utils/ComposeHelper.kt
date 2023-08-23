package com.intermarche.moninter.ui.designsystem.utils

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.design_system.BuildConfig

val DP_8 = 8.dp
val DP_12 = 12.dp
val DP_16 = 16.dp
val DP_24 = 24.dp

@Composable
fun quantityStringResourceWithZero(
    @PluralsRes id: Int,
    quantity: Int,
    @StringRes zeroId: Int,
    vararg formatArgs: Any,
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
    vararg formatArgs: Any,
): String {
    return LocalContext.current.resources.getQuantityString(id, quantity, *formatArgs)
}

@Composable
fun getContentDescriptionForAutomation(
    @StringRes id: Int,
    isActiveForProd: Boolean = false,
): String? = if (BuildConfig.DEBUG || isActiveForProd) {
    stringResource(id = id)
} else {
    null
}

fun stringRes(@StringRes resId: Int, vararg args: Any) =
    LabelHolder.StringResData(resId = resId, formatArgs = args.asList())

fun quantityStringRes(@PluralsRes resId: Int, quantity: Int, vararg args: Any) =
    LabelHolder.QuantityStringResData(
        resId = resId,
        quantity = quantity,
        formatArgs = args.asList(),
    )

fun htmlRes(
    @StringRes resId: Int,
    vararg args: Any,
    boldFontWeight: FontWeight = FontWeight.Bold,
) =
    LabelHolder.HtmlStringResData(resId = resId, formatArgs = args.asList(), boldFontWeight = boldFontWeight)

sealed class LabelHolder {
    data class StringData(val string: String) : LabelHolder()
    data class AnnotatedStringData(val annotatedString: AnnotatedString) : LabelHolder()
    data class StringResData(
        @StringRes val resId: Int,
        val formatArgs: List<Any>,
    ) : LabelHolder()

    data class QuantityStringResData(
        @PluralsRes val resId: Int,
        val quantity: Int,
        val formatArgs: List<Any>,
    ) : LabelHolder()

    data class HtmlStringResData(
        @StringRes val resId: Int,
        val formatArgs: List<Any>,
        val boldFontWeight: FontWeight = FontWeight.Bold,
    ) : LabelHolder()
}

@Suppress("SpreadOperator")
@Composable
fun toAnnotatedString(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
): AnnotatedString {
    return when {
        labelString != null -> AnnotatedString(labelString)
        labelRes != null -> AnnotatedString(stringResource(labelRes))
        labelAnnotatedString != null -> labelAnnotatedString
        labelResData != null -> when (labelResData) {
            is LabelHolder.StringData -> AnnotatedString(labelResData.string)
            is LabelHolder.AnnotatedStringData -> labelResData.annotatedString
            is LabelHolder.StringResData ->
                AnnotatedString(
                    stringResource(
                        labelResData.resId,
                        *labelResData.formatArgs.toTypedArray(),
                    ),
                )
            is LabelHolder.QuantityStringResData ->
                AnnotatedString(
                    quantityStringResource(
                        labelResData.resId,
                        labelResData.quantity,
                        *labelResData.formatArgs.toTypedArray(),
                    ),
                )
            is LabelHolder.HtmlStringResData ->
                htmlString(
                    htmlString = stringResource(
                        labelResData.resId,
                        *labelResData.formatArgs.toTypedArray(),
                    ),
                    boldFontWeight = labelResData.boldFontWeight,
                )
        }
        else -> AnnotatedString("")
    }
}

@Suppress("ComplexCondition")
@Composable
fun toNullableAnnotatedString(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
): AnnotatedString? {
    return if (labelString == null &&
        labelRes == null &&
        labelAnnotatedString == null &&
        labelResData == null
    ) {
        null
    } else {
        toAnnotatedString(labelString, labelRes, labelAnnotatedString, labelResData)
    }
}

@Suppress("SpreadOperator")
@Composable
fun toString(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
): String {
    return when {
        labelString != null -> labelString
        labelRes != null -> stringResource(labelRes)
        labelAnnotatedString != null -> labelAnnotatedString.toString()
        labelResData != null -> when (labelResData) {
            is LabelHolder.StringData -> labelResData.string
            is LabelHolder.AnnotatedStringData -> labelResData.annotatedString.toString()
            is LabelHolder.StringResData ->
                stringResource(
                    labelResData.resId,
                    *labelResData.formatArgs.toTypedArray(),
                )
            is LabelHolder.QuantityStringResData ->
                quantityStringResource(
                    labelResData.resId,
                    labelResData.quantity,
                    *labelResData.formatArgs.toTypedArray(),
                )
            is LabelHolder.HtmlStringResData ->
                htmlStringResource(labelResData.resId, *labelResData.formatArgs.toTypedArray())
                    .toString()
        }
        else -> ""
    }
}

@Suppress("ComplexCondition")
@Composable
fun toNullableString(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
): String? {
    return if (labelString == null &&
        labelRes == null &&
        labelAnnotatedString == null &&
        labelResData == null
    ) {
        null
    } else {
        toString(labelString, labelRes, labelAnnotatedString, labelResData)
    }
}

@Composable
@OptIn(ExperimentalMaterialApi::class)
fun PullRefreshBox(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberPullRefreshState(refreshing, onRefresh)
    Box(modifier = modifier.pullRefresh(state)) {
        content()
        PullRefreshIndicator(
            modifier = Modifier.align(Alignment.TopCenter),
            refreshing = refreshing,
            state = state,
        )
    }
}
