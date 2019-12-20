package com.intermarche.moninter.data.advertisement

import android.content.Context
import android.view.View

interface Banner {
    fun getView(context: Context, onAdClickListener: OnAdClickListener? = null): View
}