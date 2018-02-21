package com.intermarche.moninter.utils.android

import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan

fun CharSequence.toSpannable(): Spannable = SpannableStringBuilder(this)
fun Spannable.withColor(color: Int) = this.apply { setSpan(ForegroundColorSpan(color)) }
fun Spannable.withStrikethrough() = this.apply { setSpan(StrikethroughSpan()) }
fun Spannable.setSpan(span: Any) = setSpan(span, 0, length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)