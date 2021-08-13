package com.intermarche.moninter.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.res.ResourcesCompat
import android.util.TypedValue
import android.view.ContextThemeWrapper
import com.intermarche.moninter.R
import timber.log.Timber

/**
 * Set of custom tab extensions
 */

fun Activity.openCustomTab(url: String,
                           themeOverride: Int? = null,
                           enterAnimation: Int? = null,
                           exitAnimation: Int? = null,
                           popEnterAnimation: Int? = null,
                           popExitAnimation: Int? = null): Unit =
        openCustomTab(
                uri = Uri.parse(url),
                themeOverride = themeOverride,
                enterAnimation = enterAnimation,
                exitAnimation = exitAnimation,
                popEnterAnimation = popEnterAnimation,
                popExitAnimation = popExitAnimation
        )

fun Activity.openCustomTab(uri: Uri,
                           themeOverride: Int? = null,
                           enterAnimation: Int? = null,
                           exitAnimation: Int? = null,
                           popEnterAnimation: Int? = null,
                           popExitAnimation: Int? = null) {
    try {
        customTabsIntent(
                themeOverride = themeOverride,
                enterAnimation = enterAnimation,
                exitAnimation = exitAnimation,
                popEnterAnimation = popEnterAnimation,
                popExitAnimation = popExitAnimation
        ).launchUrl(this, uri)
    } catch (e: ActivityNotFoundException) {
        Timber.e(e)
    }
}

private fun Activity.customTabsIntent(themeOverride: Int? = null,
                                      enterAnimation: Int? = null,
                                      exitAnimation: Int? = null,
                                      popEnterAnimation: Int? = null,
                                      popExitAnimation: Int? = null): CustomTabsIntent {
    val builder = CustomTabsIntent.Builder()
    builder.setShowTitle(true)

    val accentAttribute = TypedValue()

    // Force customTab to be played inside a AppTheme context if override
    val context: Context = if (themeOverride == null) {
        this
    } else {
        ContextThemeWrapper(this, themeOverride)
    }

    context.run {
        if (theme.resolveAttribute(R.attr.colorAccent, accentAttribute, true)) {
            builder.setToolbarColor(ResourcesCompat.getColor(resources, accentAttribute.resourceId, theme))
        }
    }
    enterAnimation?.let { builder.setStartAnimations(this, enterAnimation, exitAnimation ?: 0) }
    popEnterAnimation?.let { builder.setExitAnimations(this, popEnterAnimation, popExitAnimation ?: 0) }

    return builder.build()
}
