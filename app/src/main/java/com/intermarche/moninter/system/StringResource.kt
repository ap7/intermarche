package com.intermarche.moninter.system

import android.content.Context

class StringResource(private val context: Context) {
    fun getValue(resId: Int) = context.getString(resId)
    fun getValue(resId: Int, vararg args: Any) = context.getString(resId, *args)
}