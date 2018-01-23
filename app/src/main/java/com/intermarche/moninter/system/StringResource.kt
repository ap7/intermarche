package com.intermarche.moninter.system

import android.content.Context

class StringResource(private val context: Context) {
    fun getValue(resId: Int) = context.getString(resId)
    fun getValue(resId: Int, vararg args: Any) = context.getString(resId, *args)
    fun getValue(resId: Int, quantity: Int) = context.resources.getQuantityString(resId, quantity)
    fun getValue(resId: Int, quantity: Int, vararg args: Any) = context.resources.getQuantityString(resId, quantity, *args)
}