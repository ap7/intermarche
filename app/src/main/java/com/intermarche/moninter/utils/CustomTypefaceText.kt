package com.intermarche.moninter.utils

import android.text.Spannable
import android.text.SpannableString

class CustomTypefaceText(customTypefaceSpan: CustomTypefaceSpan, text: CharSequence) :
    CharSequence,
    Spannable {
    private val mText: SpannableString = SpannableString(text).apply {
        setSpan(
            customTypefaceSpan,
            0,
            text.length,
            Spannable.SPAN_INCLUSIVE_INCLUSIVE,
        )
    }

    override val length: Int
        get() = mText.length

    override fun get(index: Int): Char {
        return mText[index]
    }

    override fun subSequence(startIndex: Int, endIndex: Int): CharSequence {
        return mText.subSequence(startIndex, endIndex)
    }

    override fun toString(): String {
        return mText.toString()
    }

    fun getChars(start: Int, end: Int, dest: CharArray, off: Int) {
        mText.getChars(start, end, dest, off)
    }

    override fun getSpanStart(what: Any): Int {
        return mText.getSpanStart(what)
    }

    override fun getSpanEnd(what: Any): Int {
        return mText.getSpanEnd(what)
    }

    override fun getSpanFlags(what: Any): Int {
        return mText.getSpanFlags(what)
    }

    override fun <T> getSpans(queryStart: Int, queryEnd: Int, kind: Class<T>): Array<T> {
        return mText.getSpans(queryStart, queryEnd, kind)
    }

    override fun nextSpanTransition(start: Int, limit: Int, kind: Class<*>): Int {
        return mText.nextSpanTransition(start, limit, kind)
    }

    override fun equals(other: Any?): Boolean {
        return other is CustomTypefaceText && mText == other.mText
    }

    override fun hashCode(): Int {
        return mText.hashCode()
    }

    override fun setSpan(what: Any, start: Int, end: Int, flags: Int) {
        mText.setSpan(what, start, end, flags)
    }

    override fun removeSpan(what: Any) {
        mText.removeSpan(what)
    }
}
