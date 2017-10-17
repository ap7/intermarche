package com.intermarche.moninter.ui

import android.text.TextPaint
import android.text.style.UnderlineSpan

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
