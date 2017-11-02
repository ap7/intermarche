package com.intermarche.moninter.data

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.Store


class IntermarcheUserProfile(private val localPreferences: LocalPreferences,
                             private val onlinePreferences: OnlinePreferences) : UserProfile {

    override fun isLoyaltyPending(): Boolean {
        return getAccount()!!.isLoyaltyPending
    }

    override fun hasLoyaltyCard(): Boolean {
        return getAccount()!!.loyaltyCard != null
    }

    override fun saveDriveStore(store: Store) {
        localPreferences.saveDriveStore(store)
    }

    override fun getDriveStore(): Store? {
        return localPreferences.getDriveStore()
    }

    override fun removeDriveStore() {
        localPreferences.removeDriveStore()
    }

    override fun containsDriveStore(): Boolean {
        return localPreferences.containsDriveStore()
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
        return onlinePreferences.getLoyaltyStore()
    }

    override fun removeLoyaltyStore() {
        onlinePreferences.removeAuthProfile()
    }

    override fun containsLoyaltyStore(): Boolean {
        return onlinePreferences.containsLoyaltyStore()
    }
}
