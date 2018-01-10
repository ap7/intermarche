package com.intermarche.moninter.utils

import android.app.Activity
import android.support.customtabs.CustomTabsIntent
import android.support.v4.content.res.ResourcesCompat
import android.util.TypedValue
import com.intermarche.moninter.R

/**
 * Set of custom tab extensions
 */

fun Activity.customTabsIntent(): CustomTabsIntent {
    val builder = CustomTabsIntent.Builder()
    builder.setShowTitle(true)

    val accentAttribute = TypedValue()
    if (theme.resolveAttribute(R.attr.colorAccent, accentAttribute, true)) {
        builder.setToolbarColor(ResourcesCompat.getColor(resources, accentAttribute.resourceId, theme))
    }

    return builder.build()
}
