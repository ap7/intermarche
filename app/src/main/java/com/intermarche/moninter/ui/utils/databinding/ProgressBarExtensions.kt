package com.intermarche.moninter.ui.utils.databinding

import android.widget.ProgressBar
import androidx.databinding.BindingAdapter

/**
 * Fix a bug on ProgressBar : progress is not updated when data did not change between 2 "set" actions.
 * Problem is that when view is hidden (saveInstanceState on fragment shelve) then re-shown (fragment resumed),
 * then progress is lost.
 *
 * @see [https://stackoverflow.com/questions/4348032/android-progressbar-does-not-update-progress-view-drawable]
 */
@BindingAdapter("fixProgress", "fixSecondaryProgress", "fixMax", requireAll = false)
fun fixProgressBarBehavior(
    view: ProgressBar,
    fixProgress: Int?,
    fixSecondaryProgress: Int?,
    fixMax: Int?,
) {
    val progress = fixProgress ?: view.progress
    val secondaryProgress = fixSecondaryProgress ?: view.secondaryProgress
    val max = fixMax ?: view.max

    view.apply {
        this.progress = 0 // Fix
        this.secondaryProgress = 0 // Fix

        this.max = max
        this.progress = progress
        this.secondaryProgress = secondaryProgress
    }
}
