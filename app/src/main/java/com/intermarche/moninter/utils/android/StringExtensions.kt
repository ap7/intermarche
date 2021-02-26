package com.intermarche.moninter.utils.android

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.text.Html
import android.text.Spannable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.TextAppearanceSpan
import androidx.annotation.StyleRes
import com.intermarche.moninter.R
import java.util.regex.Pattern

fun CharSequence.toSpannable(): Spannable = SpannableString(this)
fun Spannable.withColor(color: Int) = this.apply { setSpan(ForegroundColorSpan(color)) }
fun Spannable.withStrikethrough() = this.apply { setSpan(StrikethroughSpan()) }
fun Spannable.setSpan(span: Any) = setSpan(span, 0, length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
fun Spannable.withSpan(span: Any, start: Int = 0, end: Int = this.length, flags: Int = Spannable.SPAN_INCLUSIVE_EXCLUSIVE) = apply { setSpan(span, start, end, flags) }
fun String.toHtmlSpanned(): Spanned {
    val format = replace("\n", "<br>")
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(format, Html.FROM_HTML_MODE_LEGACY)
    } else {
        @Suppress("DEPRECATION")
        Html.fromHtml(format)
    } ?: SpannableString("")
}

fun String.withAppearance(context: Context, @StyleRes appearance: Int) = toSpannable().withSpan(TextAppearanceSpan(context, appearance))

fun String.toCategoryFormat(context: Context): String {
    return context.resources.getString(R.string.product_cell_category,this)
}

fun String.containsHtml(): Boolean {
    return Pattern.compile("(<([^>]+)>)").matcher(this).find()
}

@SuppressLint("DefaultLocale")
fun String.capitalized():String {
    return this.split(" ").joinToString(" ") {
        it.toLowerCase().capitalize()
    }
}
/**
 * returns map of error values. Map<error key, error value>
 */
fun String.getErrorTextValues(): Map<String, String> {
    return try {
        val regex = "\\{{2}(.*?)\\}{2}"
        val pattern = Pattern.compile(regex)
        val matcher = pattern.matcher(this)
        val foundItems = mutableMapOf<String, String>()
        while (matcher.find()) {
            matcher.group(1)?.let {
                val value = it.split("=")
                foundItems[value[0]] = value[1]
            }
        }
        foundItems
    } catch (e: Exception) {
        emptyMap()
    }
}
