package com.intermarche.moninter.data.local

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesUnavailableRepository(context: Context) {
    private val SHARED_PREFS_UNAVAILABLE = "sharedprefs_unavailable"
    private val SHARED_PREFS_UNAVAILABLE_SEEN_NUMBER_KEY = "unavailable_seen_number"
    private val SHARED_PREFS_UNAVAILABLE_SEEN_KEY = "unavailable_seen"

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(SHARED_PREFS_UNAVAILABLE, Context.MODE_PRIVATE)

    fun getUnavailableSeen(): Int {
        return sharedPreferences.getInt(SHARED_PREFS_UNAVAILABLE_SEEN_NUMBER_KEY, 0)
    }

    fun increaseSeenNumber() {
        sharedPreferences.edit().putInt(SHARED_PREFS_UNAVAILABLE_SEEN_NUMBER_KEY, getUnavailableSeen() + 1).apply()
    }

    fun seenForm() {
        sharedPreferences.edit().putBoolean(SHARED_PREFS_UNAVAILABLE_SEEN_KEY, true).apply()
    }

    fun hasSeenForm() = sharedPreferences.getBoolean(SHARED_PREFS_UNAVAILABLE_SEEN_KEY, false)

    fun reset() {
        sharedPreferences.edit().clear().apply()
    }

}
