package com.intermarche.moninter.data

import com.google.gson.Gson
import com.intermarche.moninter.data.auth.AuthToken
import com.intermarche.moninter.data.store.Store

class UserPreferences(private val preferencesStorage: PreferencesStorage,
                      private val gson: Gson) {

    companion object {
        private const val STORE_KEY = "selected_store"
        private const val TOKEN_KEY = "token"
    }

    fun saveStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(STORE_KEY, gson.toJson(store))
        }
    }

    fun getStore(): Store? {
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

    fun saveToken(token: AuthToken) {
        synchronized(this) {
            preferencesStorage.save(TOKEN_KEY, token.accessToken)
        }
    }

    fun removeToken() {
        synchronized(this) {
            preferencesStorage.remove(TOKEN_KEY)
        }
    }

    fun containsToken(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(TOKEN_KEY)
        }
    }


}