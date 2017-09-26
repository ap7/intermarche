package com.intermarche.moninter.data

import com.google.gson.Gson
import com.intermarche.moninter.data.auth.AuthToken
import com.intermarche.moninter.data.store.Store

interface OnlinePreferences {

    fun saveToken(token: AuthToken)
    fun getToken(): String?
    fun removeToken()
    fun containsToken(): Boolean

    fun saveLoyaltyStore(store: Store)
    fun getLoyaltyStore(): Store?
    fun removeLoyaltyStore()
    fun containsLoyaltyStore(): Boolean
}

class IntermarcheOnlinePreferences(private val preferencesStorage: PreferencesStorage,
                                   private val gson: Gson) : OnlinePreferences {

    companion object {
        private const val LOYALTY_STORE_KEY = "loyalty_selected_store"
        private const val TOKEN_KEY = "token"
    }


    override fun getToken(): String? {
        synchronized(this) {
            return preferencesStorage.get(TOKEN_KEY)
        }
    }

    override fun saveToken(token: AuthToken) {
        synchronized(this) {
            preferencesStorage.save(TOKEN_KEY, token.accessToken)
        }
    }

    override fun removeToken() {
        synchronized(this) {
            preferencesStorage.remove(TOKEN_KEY)
        }
    }

    override fun containsToken(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(TOKEN_KEY)
        }
    }

    override fun saveLoyaltyStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(LOYALTY_STORE_KEY, gson.toJson(store))
        }
    }

    override fun getLoyaltyStore(): Store? {
        synchronized(this) {
            return try {
                val storeJson = preferencesStorage.get(LOYALTY_STORE_KEY)
                storeJson?.let { gson.fromJson(it, Store::class.java) }
            } catch (e: Exception) {
                removeLoyaltyStore()
                null
            }
        }
    }

    override fun removeLoyaltyStore() {
        synchronized(this) {
            preferencesStorage.remove(LOYALTY_STORE_KEY)
        }
    }

    override fun containsLoyaltyStore(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(LOYALTY_STORE_KEY)
        }
    }

}