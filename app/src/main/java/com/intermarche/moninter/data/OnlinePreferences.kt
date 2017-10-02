package com.intermarche.moninter.data

import com.google.gson.Gson
import com.intermarche.moninter.data.account.Account
import com.intermarche.moninter.data.auth.AuthProfile
import com.intermarche.moninter.data.store.Store

interface OnlinePreferences {

    fun saveAuthProfile(authProfile: AuthProfile)
    fun getAuthProfile(): AuthProfile?
    fun removeAuthProfile()
    fun containsAuthProfile(): Boolean

    fun saveAccount(account: Account)
    fun getAccount(): Account?
    fun removeAccount()
    fun containsAccount(): Boolean

    fun saveLoyaltyStore(store: Store)
    fun getLoyaltyStore(): Store?
    fun removeLoyaltyStore()
    fun containsLoyaltyStore(): Boolean
}

class IntermarcheOnlinePreferences(private val preferencesStorage: PreferencesStorage,
                                   private val gson: Gson) : OnlinePreferences {

    companion object {
        private const val LOYALTY_STORE_KEY = "loyalty_selected_store"
        private const val AUTH_PROFILE_KEY = "auth_profile"
        private const val USER_ACCOUNT_KEY = "user_account"
    }

    override fun getAuthProfile(): AuthProfile? {
        synchronized(this) {
            return try {
                val storeJson = preferencesStorage.get(AUTH_PROFILE_KEY)
                storeJson?.let { gson.fromJson(it, AuthProfile::class.java) }
            } catch (e: Exception) {
                removeLoyaltyStore()
                null
            }
        }
    }

    override fun saveAuthProfile(authProfile: AuthProfile) {
        synchronized(this) {
            preferencesStorage.save(AUTH_PROFILE_KEY, gson.toJson(authProfile))
        }
    }

    override fun removeAuthProfile() {
        synchronized(this) {
            preferencesStorage.remove(AUTH_PROFILE_KEY)
        }
    }

    override fun containsAuthProfile(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(AUTH_PROFILE_KEY)
        }
    }

    override fun saveAccount(account: Account) {
        synchronized(this) {
            preferencesStorage.save(USER_ACCOUNT_KEY, gson.toJson(account))
        }
    }

    override fun getAccount(): Account? {
        synchronized(this) {
            return try {
                val storeJson = preferencesStorage.get(USER_ACCOUNT_KEY)
                storeJson?.let { gson.fromJson(it, Account::class.java) }
            } catch (e: Exception) {
                removeLoyaltyStore()
                null
            }
        }
    }

    override fun removeAccount() {
        synchronized(this) {
            preferencesStorage.remove(USER_ACCOUNT_KEY)
        }
    }

    override fun containsAccount(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(USER_ACCOUNT_KEY)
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