package com.intermarche.moninter.data

import com.intermarche.moninter.data.auth.AuthToken
import com.intermarche.moninter.data.store.Store

interface UserProfilePreferences : OnlinePreferences, LocalPreferences

class IntermarcheUserProfilePreferences(private val localPreferences: LocalPreferences,
                                        private val onlinePreferences: OnlinePreferences) : UserProfilePreferences {

    override fun saveStore(store: Store) {
        localPreferences.saveStore(store)
    }

    override fun getStore(): Store? {
        return localPreferences.getStore()
    }

    override fun removeStore() {
        localPreferences.removeStore()
    }

    override fun containsStore(): Boolean {
        return localPreferences.containsStore()
    }

    override fun getToken(): String? {
        return onlinePreferences.getToken()
    }

    override fun saveToken(token: AuthToken) {
        onlinePreferences.saveToken(token)
    }

    override fun removeToken() {
        onlinePreferences.removeToken()
    }

    override fun containsToken(): Boolean {
        return onlinePreferences.containsToken()
    }

    override fun saveLoyaltyStore(store: Store) {
        onlinePreferences.saveLoyaltyStore(store)
    }

    override fun getLoyaltyStore(): Store? {
        return onlinePreferences.getLoyaltyStore() ?: getStore()
    }

    override fun removeLoyaltyStore() {
        onlinePreferences.removeToken()
    }

    override fun containsLoyaltyStore(): Boolean {
        return onlinePreferences.containsLoyaltyStore()
    }

}