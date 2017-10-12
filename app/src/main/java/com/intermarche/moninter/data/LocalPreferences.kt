package com.intermarche.moninter.data

import com.google.gson.Gson
import com.intermarche.moninter.data.store.Store

interface LocalPreferences {
    fun saveDriveStore(store: Store)
    fun getDriveStore(): Store?
    fun removeDriveStore()
    fun containsDriveStore(): Boolean
}

class IntermarcheLocalPreferences(private val preferencesStorage: PreferencesStorage,
                                  private val gson: Gson) : LocalPreferences {

    companion object {
        private const val STORE_KEY = "selected_store"
    }

    override fun saveDriveStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(STORE_KEY, gson.toJson(store))
        }
    }

    override fun getDriveStore(): Store? {
        return synchronized(this) {
            try {
                val storeJson = preferencesStorage.get(STORE_KEY)
                storeJson?.let { gson.fromJson(it, Store::class.java) }
            } catch (e: Exception) {
                removeDriveStore()
                null
            }
        }
    }

    override fun removeDriveStore() {
        synchronized(this) {
            preferencesStorage.remove(STORE_KEY)
        }
    }

    override fun containsDriveStore(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(STORE_KEY)
        }
    }

}