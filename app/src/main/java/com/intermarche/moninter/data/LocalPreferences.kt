package com.intermarche.moninter.data

import com.google.gson.Gson
import com.intermarche.moninter.data.store.Store

interface LocalPreferences {
    fun saveStore(store: Store)
    fun getStore(): Store?
    fun removeStore()
    fun containsStore(): Boolean
}

class IntermarcheLocalPreferences(private val preferencesStorage: PreferencesStorage,
                                  private val gson: Gson) : LocalPreferences {

    companion object {
        private const val STORE_KEY = "selected_store"
    }

    override fun saveStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(STORE_KEY, gson.toJson(store))
        }
    }

    override fun getStore(): Store? {
        return synchronized(this) {
            return try {
                val storeJson = preferencesStorage.get(STORE_KEY)
                storeJson?.let { gson.fromJson(it, Store::class.java) }
            } catch (e: Exception) {
                removeStore()
                null
            }
        }
    }

    override fun removeStore() {
        synchronized(this) {
            preferencesStorage.remove(STORE_KEY)
        }
    }

    override fun containsStore(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(STORE_KEY)
        }
    }

}