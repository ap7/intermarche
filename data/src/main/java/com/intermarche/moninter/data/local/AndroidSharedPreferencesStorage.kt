package com.intermarche.moninter.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.intermarche.moninter.domain.PreferencesStorage

class AndroidSharedPreferencesStorage(context: Context) : PreferencesStorage {

    companion object {
        const val COMMUN_SHAREDPREF_FILENAME = "intermarche_preferences"
    }

    private val sharedPref: SharedPreferences =
        context.getSharedPreferences(COMMUN_SHAREDPREF_FILENAME, Context.MODE_PRIVATE)

    override fun get(key: String): String? {
        return sharedPref.getString(key, null)
    }

    override fun getLong(key: String): Long {
        return sharedPref.getLong(key, 0)
    }

    override fun save(key: String, value: String) {
        sharedPref.edit {
            putString(key, value)
        }
    }

    override fun save(key: String, value: Long) {
        sharedPref.edit {
            putLong(key, value)
        }
    }

    override fun contains(key: String): Boolean {
        return sharedPref.contains(key)
    }

    override fun remove(key: String) {
        sharedPref.edit {
            remove(key)
        }
    }

    override fun getSet(key: String): Set<String> =
        sharedPref.getStringSet(key, emptySet()) as Set<String>

    override fun addToSet(key: String, value: String) {
        val newSet = getSet(key) + value
        sharedPref.edit {
            putStringSet(key, newSet)
        }
    }

    override fun save(key: String, value: Set<String>) {
        sharedPref.edit {
            putStringSet(key, value)
        }
    }

    override fun clear() {
        sharedPref.edit {
            clear()
        }
    }

    override fun save(key: String, value: Boolean) {
        sharedPref.edit {
            putBoolean(key, value)
        }
    }

    override fun getBoolean(key: String, default: Boolean): Boolean {
        return sharedPref.getBoolean(key, default)
    }
}
