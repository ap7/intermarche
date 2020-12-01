package com.intermarche.moninter.utils

import android.content.SharedPreferences
import android.graphics.Typeface
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetView
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.utils.databinding.isFullyVisible

const val SHARED_PREFS_HIGHLIGHT = "sharedprefs_highlight"

const val HIGHLIGHT_LIST = "highlight_1"
const val HIGHLIGHT_CUSTOM_LIST = "highlight_1_custom"
const val HIGHLIGHT_PRODUCT_DETAILS = "highlight_2"

object TapTargetUtils {

    private lateinit var sharedPreferences: SharedPreferences

    fun init(sharedPreferences: SharedPreferences) {
        TapTargetUtils.sharedPreferences = sharedPreferences
    }

    fun canShowHighlight(key: String): Boolean {
        return !sharedPreferences.contains(key) && FeatureFlippingConfig.isFeatureDiscoverySmartConsoEnabled()
    }

    private fun asSeenHighlight(key: String) {
        sharedPreferences.edit().putBoolean(key, true).apply()
    }

    fun showHighlight(activity: AppCompatActivity, key: String, viewbounds: View, title: Int, desc: Int, listener: TapTargetView.Listener? = null, targetRadius: Int = 44) {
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

    fun resetHighlight() {
        sharedPreferences.edit().clear().apply()
    }

    fun computeScoreHighlight(activity: AppCompatActivity, view: View, customScore: Boolean) {
        if (customScore) {
            showHighlight(activity, HIGHLIGHT_CUSTOM_LIST, view, R.string.score_custom_highlight_product_1_title, R.string.score_custom_highlight_product_1_desc)
        } else if (canShowHighlight(HIGHLIGHT_CUSTOM_LIST)) {
            // If we didn't already show the custom highlight and we are in standard score, we can show this one
            showHighlight(activity, HIGHLIGHT_LIST, view, R.string.score_highlight_product_1_title, R.string.score_highlight_product_1_desc)
        }
    }
}
