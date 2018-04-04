package com.intermarche.moninter.data.network

import com.google.gson.Gson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.Store
import io.reactivex.Observable
import io.reactivex.rxkotlin.toMaybe
import io.reactivex.subjects.PublishSubject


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
                val authProfile = preferencesStorage.get(AUTH_PROFILE_KEY)
                authProfile?.let { gson.fromJson(it, AuthProfile::class.java) }
            } catch (e: Exception) {
                signOut()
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
            accountObservable.onNext(account)
        }
    }

    override fun getAccount(): Account? {
        synchronized(this) {
            return try {
                val storeJson = preferencesStorage.get(USER_ACCOUNT_KEY)
                storeJson?.let { gson.fromJson(it, Account::class.java) }
            } catch (e: Exception) {
                signOut()
                null
            }
        }
    }

    private val accountObservable = PublishSubject.create<Account>()

    override fun observeAccount(): Observable<Account> =
            getAccount().toMaybe().toObservable().concatWith(accountObservable)


    private fun signOut() {
        removeAccount()
        removeAuthProfile()
        removeLoyaltyStore()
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
