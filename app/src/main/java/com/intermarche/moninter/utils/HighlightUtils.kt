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

    fun asSeenHighlight(key: Highlights) = isHighlightShownUseCase.hasSeenHighlight(key)


    fun showHighlight(activity: AppCompatActivity, key: Highlights, viewbounds: View, title: Int, desc: Int, listener: TapTargetView.Listener? = null, targetRadius: Int = 44) {
        // Last safety check with the viewbounds
        if (canShowHighlight(key) && viewbounds.isShown && viewbounds.isFullyVisible()) {
            asSeenHighlight(key)
            TapTargetView.showFor(activity,
                                  TapTarget.forView(viewbounds,
                                                    activity.resources.getString(title),
                                                    activity.resources.getString(desc))
                                          .outerCircleColor(R.color.smart_conso_feature_discovery)
                                          .textColor(R.color.white)
                                          .descriptionTextColor(R.color.white)
                                          .transparentTarget(true)
                                          .targetRadius(targetRadius)
                                          .textTypeface(FontProvider.getFont(activity, FontProvider.FontType.INTER, Typeface.NORMAL)), listener)
        }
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
