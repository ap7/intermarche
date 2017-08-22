package com.intermarche.moninter.data

import com.google.gson.Gson
import com.intermarche.moninter.data.store.Store

class UserPreferences(private val preferencesStorage: PreferencesStorage,
                      private val gson: Gson) {

    companion object {
        private const val STORE_KEY = "selected_store"
    }

    fun saveStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(STORE_KEY, gson.toJson(store))
        }
    }

    fun getStore(): Store? {
        synchronized(this) {
            try {
                val storeJson = preferencesStorage.get(STORE_KEY)
                return storeJson?.let { gson.fromJson(it, Store::class.java) }
            } catch (e: Exception) {
                removeStore()
                return null
            }
        }
    }

    fun removeStore() {
        synchronized(this) {
            preferencesStorage.remove(STORE_KEY)
        }
    }

    fun containsStore(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(STORE_KEY)
        }
    }

}