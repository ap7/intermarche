package com.intermarche.moninter.data

import com.intermarche.moninter.data.account.Account
import com.intermarche.moninter.data.auth.AuthProfile
import com.intermarche.moninter.data.store.Store

interface UserProfile : OnlinePreferences, LocalPreferences

class IntermarcheUserProfile(private val localPreferences: LocalPreferences,
                             private val onlinePreferences: OnlinePreferences) : UserProfile {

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

    override fun getAuthProfile(): AuthProfile? {
        return onlinePreferences.getAuthProfile()
    }

    override fun saveAuthProfile(authProfile: AuthProfile) {
        onlinePreferences.saveAuthProfile(authProfile)
    }

    override fun removeAuthProfile() {
        onlinePreferences.removeAuthProfile()
    }

    override fun containsAuthProfile(): Boolean {
        return onlinePreferences.containsAuthProfile()
    }

    override fun saveAccount(account: Account) {
        onlinePreferences.saveAccount(account)
    }

    override fun getAccount(): Account? {
        return onlinePreferences.getAccount()
    }

    override fun removeAccount() {
        onlinePreferences.removeAccount()
    }

    override fun containsAccount(): Boolean {
        return onlinePreferences.containsAccount()
    }

    override fun saveLoyaltyStore(store: Store) {
        onlinePreferences.saveLoyaltyStore(store)
    }

    override fun getLoyaltyStore(): Store? {
        return onlinePreferences.getLoyaltyStore() ?: getStore()
    }

    override fun removeLoyaltyStore() {
        onlinePreferences.removeAuthProfile()
    }

    override fun containsLoyaltyStore(): Boolean {
        return onlinePreferences.containsLoyaltyStore()
    }

}