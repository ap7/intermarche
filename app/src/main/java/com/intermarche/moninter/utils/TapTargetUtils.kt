package com.intermarche.moninter.utils

import android.content.SharedPreferences
import android.graphics.Typeface
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping

const val SHARED_PREFS_HIGHLIGHT = "sharedprefs_highlight"

const val HIGHLIGHT_LIST = "highlight_1"
const val HIGHLIGHT_PRODUCT_1 = "highlight_2"
const val HIGHLIGHT_PRODUCT_2 = "highlight_3"

object TapTargetUtils {

    private lateinit var sharedPreferences: SharedPreferences

    fun init(sharedPreferences: SharedPreferences) {
        TapTargetUtils.sharedPreferences = sharedPreferences
    }

    private fun canShowHighlight(key: String): Boolean {
        return !sharedPreferences.contains(key) && LocalFeatureFlipping.isFeatureDiscoverySmartConso()
    }

    private fun asSeenHighlight(key: String) {
        sharedPreferences.edit().putBoolean(key, true).apply()
    }

    fun showHighlight(activity: AppCompatActivity, key: String, viewbounds: View, title: Int, desc: Int, listener: TapTargetView.Listener? = null, targetRadius: Int = 44) {
        if (canShowHighlight(key)) {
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
}
