package com.intermarche.moninter.data

import android.content.Context
import com.intermarche.moninter.R
import io.reactivex.Maybe

interface PreferencesStorage {

    fun contains(savedStoreKey: String): Boolean
    fun observeStoreSaved(): Maybe<String>
    fun get(key: String): String
    fun save(key: String, value: String)
}

class AndroidSharedPreferencesStorage(private val context: Context) : PreferencesStorage {

    val fileNameKey: String = context.getString(R.string.store_preference_file_key)

    override fun get(key: String): String {
        val sharedPref = context.getSharedPreferences(fileNameKey, Context.MODE_PRIVATE)
        return sharedPref.getString(key, "")
    }

    override fun save(key: String, value: String) {
        val sharedPref = context.getSharedPreferences(fileNameKey, Context.MODE_PRIVATE)
        sharedPref.edit().putString(key, value).apply()
    }

    override fun contains(savedStoreKey: String): Boolean {
        val sharedPref = context.getSharedPreferences(fileNameKey, Context.MODE_PRIVATE)
        return sharedPref.contains(savedStoreKey)
    }

    override fun observeStoreSaved(): Maybe<String> {
        return Maybe.create <String> { emitter ->
            emitter.onSuccess(get(context.getString(R.string.store_preference_selected_store)))
        }
    }

}