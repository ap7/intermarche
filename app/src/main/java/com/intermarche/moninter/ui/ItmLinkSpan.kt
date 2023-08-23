package com.intermarche.moninter.ui

import android.text.Spannable
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.text.style.UnderlineSpan
import android.widget.TextView
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.show

/**
 * Created by syldesca on 09/10/2017.
 */
class ItmLinkSpan : UnderlineSpan() {
    override fun updateDrawState(ds: TextPaint) {
        super.updateDrawState(ds)
        ds.isUnderlineText = false
        ds.isFakeBoldText = true
    }
}

fun TextView.setTextUrlSpan(stringId: Int) {
    val termsOfService = resources.getString(stringId)
    setTextUrlSpan(termsOfService)
    show()
}

fun TextView.setTextUrlSpan(string: String) {
    val spannable = string.toHtmlSpanned() as Spannable
    for (urlSpan in spannable.getSpans(0, spannable.length, URLSpan::class.java)) {
        spannable.setSpan(
            ItmLinkSpan(),
            spannable.getSpanStart(urlSpan),
            spannable.getSpanEnd(urlSpan),
            0,
        )
    }
    movementMethod = LinkMovementMethod.getInstance()
    wording = spannable
}
