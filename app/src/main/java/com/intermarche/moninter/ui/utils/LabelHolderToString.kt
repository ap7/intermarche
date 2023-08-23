package com.intermarche.moninter.ui.utils

import android.content.Context
import androidx.core.text.HtmlCompat
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Suppress("SpreadOperator")
fun LabelHolder.toCharSequence(context: Context): CharSequence {
    return when (this) {
        is LabelHolder.StringData -> string
        is LabelHolder.AnnotatedStringData -> annotatedString.toString()
        is LabelHolder.StringResData ->
            context.getString(resId, *formatArgs.toTypedArray())
        is LabelHolder.QuantityStringResData ->
            context.resources.getQuantityString(
                resId,
                quantity,
                *formatArgs.toTypedArray(),
            )
        is LabelHolder.HtmlStringResData ->
            HtmlCompat.fromHtml(
                context.getString(resId, *formatArgs.toTypedArray()),
                HtmlCompat.FROM_HTML_MODE_LEGACY,
            )
    }
}

fun LabelHolder.asString(context: Context): String = toCharSequence(context).toString()
