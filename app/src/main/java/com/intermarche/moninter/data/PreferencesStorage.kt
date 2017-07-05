package com.intermarche.moninter.data

import android.content.Context
import android.content.SharedPreferences

interface PreferencesStorage {

    fun contains(savedStoreKey: String): Boolean
    fun get(key: String): String
    fun save(key: String, value: String)
    fun  remove(storeKey: String)
}

class AndroidSharedPreferencesStorage(private val context: Context) : PreferencesStorage {

    private val fileNameKey: String = "intermarche_preferences"

    private val sharedPref: SharedPreferences = context.getSharedPreferences(fileNameKey, Context.MODE_PRIVATE)

    override fun get(key: String): String {
        return sharedPref.getString(key, "")
    }

    override fun save(key: String, value: String) {
        sharedPref.edit().putString(key, value).apply()
    }

    override fun contains(savedStoreKey: String): Boolean {
        return sharedPref.contains(savedStoreKey)
    }

    override fun remove(savedStoreKey: String) {
        sharedPref.edit().remove(savedStoreKey).apply()
    }
}