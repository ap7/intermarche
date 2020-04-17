package com.intermarche.moninter.data.advertisement

import android.view.View
import android.view.ViewGroup

interface Banner {
    fun getView(parent: ViewGroup,inList:Boolean): View
    fun setOnAdClickListener(onAdClickListener: OnAdClickListener? = null)
}