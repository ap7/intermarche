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
            Highlights.HIGHLIGHT_SCAN_HOME -> "highlight_scan_home"
            Highlights.HIGHLIGHT_SCAN_DETAIL -> "highlight_scan_details"
            Highlights.STICKERS_MANUAL -> "stickers_manual"
            Highlights.STICKERS_HIGHLIGHT_ONBOARDING -> "stickers_highlight_onboarding"
        }
    }
}
