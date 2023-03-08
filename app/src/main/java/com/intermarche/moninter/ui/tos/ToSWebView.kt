package com.intermarche.moninter.ui.tos

import android.content.Context
import android.util.AttributeSet
import android.webkit.WebView

class ToSWebView(context: Context, attrs: AttributeSet? = null) : WebView(context, attrs) {

    interface OnScrollListener {
        fun onBottomReached()
    }

    private var scrollListener: OnScrollListener? = null

    fun setOnScrollListener(listener: OnScrollListener) {
        scrollListener = listener
    }

    override fun onOverScrolled(scrollX: Int, scrollY: Int, clampedX: Boolean, clampedY: Boolean) {
        super.onOverScrolled(scrollX, scrollY, clampedX, clampedY)
        if (clampedY && scrollY != 0) {
            scrollListener?.onBottomReached()
        }
    }

    fun goToBottom() {
        pageDown(true)
        scrollListener?.onBottomReached()
    }
}
