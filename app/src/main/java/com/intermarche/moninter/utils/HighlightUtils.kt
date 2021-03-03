package com.intermarche.moninter.utils

import android.content.Context
import android.graphics.Typeface
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.ui.utils.databinding.isFullyVisible


class HighlightUtils(private val isHighlightShownUseCase: IsHighlightShownUseCase, val context: Context) {

    fun canShowHighlight(key: Highlights): Boolean = isHighlightShownUseCase.canShowHighlight(key)

    fun hasSeenHighlight(key: Highlights) = isHighlightShownUseCase.hasSeenHighlight(key)

    fun showHighlight(activity: AppCompatActivity, key: Highlights, viewbounds: View, title: Int, desc: Int,
                      onTargetDismissed: ((TapTargetView?, Boolean) -> Unit)? = null) {
        if (canShowHighlight(key)) {
            val seen = showHighlightView(activity, viewbounds, title, desc, onTargetDismissed)
            if (seen) hasSeenHighlight(key)
        }
    }

    fun showHighlightView(activity: AppCompatActivity,
                          viewbounds: View,
                          titleRes: Int?,
                          descRes: Int?,
                          onTargetDismissed: ((TapTargetView?, Boolean) -> Unit)? = null): Boolean {
        return showHighlightView(
                activity,
                viewbounds,
                if (titleRes != null) activity.getString(titleRes) else null,
                if (descRes != null) activity.getString(descRes) else null,
                onTargetDismissed)
    }

    fun showHighlightView(
            activity: AppCompatActivity,
            viewbounds: View,
            title: CharSequence?,
            desc: CharSequence?,
            onTargetDismissed: ((TapTargetView?, Boolean) -> Unit)? = null): Boolean {
        // Last safety check with the viewbounds
        if (viewbounds.isShown && viewbounds.isFullyVisible()
                && (title != null || desc != null)) {
            val tapTarget = if (title != null) {
                TapTarget.forView(viewbounds, title, desc)
                        .titleTextSize(20)
                        .titleTypeface(FontProvider.getFont(activity, FontProvider.FontType.INTER, Typeface.NORMAL))
                        .descriptionTextSize(13)
            } else {
                TapTarget.forView(viewbounds, desc)
                        .titleTextSize(13)
            }

            tapTarget
                    .outerCircleColor(R.color.smart_conso_feature_discovery)
                    .textColor(R.color.white)
                    .transparentTarget(true)
                    .targetRadius(44)

            TapTargetView.showFor(activity, tapTarget,
                                  object : TapTargetView.Listener() {
                                      override fun onTargetDismissed(view: TapTargetView?, userInitiated: Boolean) {
                                          super.onTargetDismissed(view, userInitiated)
                                          onTargetDismissed?.invoke(view, userInitiated)
                                      }
                                  })
            return true
        }
        return false
    }

    fun computeScoreHighlight(activity: AppCompatActivity, view: View, customScore: Boolean) {
        if (customScore) {
            showHighlight(activity, Highlights.HIGHLIGHT_CUSTOM_LIST, view, R.string.score_custom_highlight_list_title, R.string.score_custom_highlight_list_desc)
        } else if (canShowHighlight(Highlights.HIGHLIGHT_CUSTOM_LIST)) {
            // If we didn't already show the custom highlight and we are in standard score, we can show this one
            showHighlight(activity, Highlights.HIGHLIGHT_LIST, view, R.string.score_standard_highlight_list_title, R.string.score_standard_highlight_list_desc)
        }
    }

    fun displayFeatureHighlightIfAvailable(highlightView: View, key: Highlights, needUserConnected: Boolean = false) {
        if (isHighlightShownUseCase.canShowHighlight(key, needUserConnected)) {
            highlightView.show(true)
        } else {
            highlightView.go()
        }
    }
}
