package com.intermarche.moninter.ui

import android.text.Spannable
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.text.style.UnderlineSpan
import android.widget.TextView
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.show

/**
 * Created by syldesca on 09/10/2017.
 */
class ItmLinkSpan() : UnderlineSpan() {
    override fun updateDrawState(ds: TextPaint?) {
        super.updateDrawState(ds)
        ds?.isUnderlineText = false
        ds?.isFakeBoldText = true
    }
}

fun TextView.setTextUrlSpan(stringId: Int) {
    val termsOfServiceSpannable = resources.getString(stringId).toHtmlSpanned() as Spannable
    for (urlSpan in termsOfServiceSpannable.getSpans(0, termsOfServiceSpannable.length, URLSpan::class.java)) {
        termsOfServiceSpannable.setSpan(ItmLinkSpan(), termsOfServiceSpannable.getSpanStart(urlSpan), termsOfServiceSpannable.getSpanEnd(urlSpan), 0)
    }
    movementMethod = LinkMovementMethod.getInstance()
    text = termsOfServiceSpannable
    show()
}
