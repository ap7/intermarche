package com.intermarche.moninter.data.local

import android.content.Context
import android.content.SharedPreferences
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.domain.onboarding.OnboardingRepository


class SharedPreferenceOnboardingRepository(context: Context): OnboardingRepository {
    private val SHARED_PREFS_HIGHLIGHT = "sharedprefs_highlight"

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(SHARED_PREFS_HIGHLIGHT, Context.MODE_PRIVATE)

    override fun isAlreadyShown(key: Highlights): Boolean {
        return sharedPreferences.contains(mapKey(key))
    }

    override fun seen(key: Highlights) {
        sharedPreferences.edit().putBoolean(mapKey(key), true).apply()
    }

    override fun reset() {
        sharedPreferences.edit().clear().apply()
    }

    private fun mapKey(key: Highlights): String {
        // This values should not be modified across version, as keys are stored in user's device.
        return when(key) {
            Highlights.HIGHLIGHT_LIST -> "highlight_1"
            Highlights.HIGHLIGHT_CUSTOM_LIST -> "highlight_1_custom"
            Highlights.HIGHLIGHT_PRODUCT_DETAILS -> "highlight_2"
            Highlights.HIGHLIGHT_PRODUCT_ADDITIVES -> "highlight_additives"
            Highlights.HIGHLIGHT_FEATURE_BOTTOM_BAR -> "highlight_feature_bottombar"
            Highlights.HIGHLIGHT_FEATURE_ACCOUNT -> "highlight_feature_account"
            Highlights.HIGHLIGHT_FEATURE_DETAIL -> "highlight_detail_product"
            Highlights.HIGHLIGHT_SCAN_HOME -> "highlight_scan_home"
            Highlights.HIGHLIGHT_SCAN_DETAIL -> "highlight_scan_details"
            Highlights.STICKERS_MANUAL -> "stickers_manual"
            Highlights.STICKERS_HIGHLIGHT_ONBOARDING -> "stickers_highlight_onboarding"
            Highlights.USABILLA_EVENT_UNAVAILABLE_SCROLL -> "unavailable_product_scroll"
        }
    }
}
