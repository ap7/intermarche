package com.intermarche.moninter.data.local.bilanconso

import android.content.Context

class ProductsByScoreDao(context: Context) {

    companion object {
        private const val SEEN_EXPLANATION = "warning_seen"
    }

    private val sharedPref =
        context.getSharedPreferences("intermarche_preferences", Context.MODE_PRIVATE)

    fun saveExplanationState(seen: Boolean) {
        sharedPref.edit().putBoolean(SEEN_EXPLANATION, seen).apply()
    }

    fun getExplanationState(): Boolean {
        return sharedPref.getBoolean(SEEN_EXPLANATION, false)
    }
}
