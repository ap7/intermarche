package com.intermarche.moninter.utils

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Typeface
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.utils.databinding.isFullyVisible

const val SHARED_PREFS_HIGHLIGHT = "sharedprefs_highlight"

const val HIGHLIGHT_LIST = "highlight_1"
const val HIGHLIGHT_CUSTOM_LIST = "highlight_1_custom"
const val HIGHLIGHT_PRODUCT_DETAILS = "highlight_2"
const val HIGHLIGHT_PRODUCT_ADDITIVES = "highlight_additives"

const val HIGHLIGHT_FEATURE_BOTTOM_BAR = "highlight_feature_bottombar"
const val HIGHLIGHT_FEATURE_ACCOUNT = "highlight_feature_account"
const val HIGHLIGHT_FEATURE_DETAIL = "highlight_detail_product"

class HighlightUtils(val context: Context, val userSession: UserSession) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(SHARED_PREFS_HIGHLIGHT, Context.MODE_PRIVATE)

    fun canShowHighlight(key: String): Boolean {
        return !sharedPreferences.contains(key) && FeatureFlippingConfig.isFeatureDiscoverySmartConsoEnabled()
    }

    fun asSeenHighlight(key: String) {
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
            showHighlight(activity, HIGHLIGHT_CUSTOM_LIST, view, R.string.score_custom_highlight_list_title, R.string.score_custom_highlight_list_desc)
        } else if (canShowHighlight(HIGHLIGHT_CUSTOM_LIST)) {
            // If we didn't already show the custom highlight and we are in standard score, we can show this one
            showHighlight(activity, HIGHLIGHT_LIST, view, R.string.score_standard_highlight_list_title, R.string.score_standard_highlight_list_desc)
        }
    }

    fun displayFeatureHighlightIfAvailable(highlightView: View, key: String, needUserConnected: Boolean = false) {
        if (canShowHighlight(key) && (userSession.isSignedIn() || !needUserConnected) && FeatureFlippingConfig.isHighlightFeatureScorePersoEnabled()) {
            highlightView.show(true)
        } else {
            highlightView.go()
        }
    }
}
