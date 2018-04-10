package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.Store
import io.reactivex.Observable

interface OnlinePreferences {

    fun saveAuthProfile(authProfile: AuthProfile)
    fun getAuthProfile(): AuthProfile?
    fun removeAuthProfile()
    fun containsAuthProfile(): Boolean

    fun saveAccount(account: Account)
    fun getAccount(): Account?
    fun observeAccount(): Observable<Account>
    fun removeAccount()
    fun containsAccount(): Boolean

    fun saveLoyaltyStore(store: Store)
    fun getLoyaltyStore(): Store?
    fun removeLoyaltyStore()
    fun containsLoyaltyStore(): Boolean
}
