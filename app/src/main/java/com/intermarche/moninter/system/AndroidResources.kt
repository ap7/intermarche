package com.intermarche.moninter.system

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.tools.wording.WordingService

class AndroidResources(private val context: Context) {
    val resources = context.resources

    fun getString(@StringRes stringRes: Int): String {
        return WordingService.getStringI18N(resources, stringRes)
    }

    fun getString(@StringRes stringRes: Int, vararg formatArgs: Any): String {
        return WordingService.getStringI18N(resources, stringRes, *formatArgs)
    }

    fun getPluralString(@PluralsRes pluralsRes: Int, quantity: Int): String {
        return WordingService.getQuantityStringI18N(resources, pluralsRes, quantity)
    }

    fun getPluralString(
        @PluralsRes pluralsRes: Int,
        quantity: Int,
        vararg formatArgs: Any,
    ): String {
        return WordingService.getQuantityStringI18N(
            MonInterApplication.resources,
            pluralsRes,
            quantity,
            *formatArgs,
        )
    }
    fun getColor(resId: Int): Int = ContextCompat.getColor(context, resId)
    fun getDimension(resId: Int): Int = resources.getDimensionPixelSize(resId)
    fun getFloat(resId: Int): Float = ResourcesCompat.getFloat(resources, resId)
    fun getDrawable(resId: Int): Drawable = resources.getDrawable(resId)
}
