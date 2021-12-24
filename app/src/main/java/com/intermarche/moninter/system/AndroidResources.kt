package com.intermarche.moninter.system

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat

class AndroidResources(private val context: Context) {
    val resources = context.resources
    fun getString(resId: Int): String = resources.getString(resId)
    fun getString(resId: Int, vararg args: Any): String = resources.getString(resId, *args)
    fun getPluralString(resId: Int, quantity: Int): String =
        resources.getQuantityString(resId, quantity)

    fun getPluralString(resId: Int, quantity: Int, vararg args: Any): String =
        resources.getQuantityString(resId, quantity, *args)

    fun getStringArray(resId: Int): Array<String> = resources.getStringArray(resId)
    fun getColor(resId: Int): Int = ContextCompat.getColor(context, resId)
    fun getDimension(resId: Int): Int = resources.getDimensionPixelSize(resId)
    fun getFloat(resId: Int): Float = ResourcesCompat.getFloat(resources, resId)
    fun getDrawable(resId: Int): Drawable = resources.getDrawable(resId)
}
