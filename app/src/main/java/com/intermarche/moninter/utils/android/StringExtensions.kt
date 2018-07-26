package com.intermarche.moninter.utils.android

import android.os.Build
import android.text.Html
import android.text.Spannable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import com.imangazaliev.slugify.Slugify

fun CharSequence.toSpannable(): Spannable = SpannableString(this)
fun Spannable.withColor(color: Int) = this.apply { setSpan(ForegroundColorSpan(color)) }
fun Spannable.withStrikethrough() = this.apply { setSpan(StrikethroughSpan()) }
fun Spannable.setSpan(span: Any) = setSpan(span, 0, length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
fun Spannable.withSpan(span: Any, start: Int = 0, end: Int = this.length, flags: Int = Spannable.SPAN_INCLUSIVE_EXCLUSIVE) = apply { setSpan(span, start, end, flags) }
fun String.toHtmlSpanned(): Spanned = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
    Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY)
} else {
    @Suppress("DEPRECATION")
    Html.fromHtml(this)
} ?: SpannableString("")


fun String.toSlugify():String{
   val slugify: Slugify = Slugify()
    slugify.withLowerCase(true)
    slugify.withUnderscoreSeparator(true)
    slugify.withCustomReplacement("'","")
    return slugify.slugify(this)
}