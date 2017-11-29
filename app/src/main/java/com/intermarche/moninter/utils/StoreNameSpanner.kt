package com.intermarche.moninter.utils

import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import com.intermarche.moninter.R.color
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName


object StoreNameSpanner {

    fun setSpan(context: Context, store: Store): SpannableString = SpannableString(store.fullStoreName)
            .apply {
                setSpan(ForegroundColorSpan(context.getColorCompat(color.accent)), 0,
                        store.modelLabel.length,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            }
}