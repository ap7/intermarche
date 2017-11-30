package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.store.Store
import io.reactivex.Observable

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val localPreferences: LocalPreferences) {

    fun signOut() {
        userSession.signOut()
    }

    fun getAccount(): Account? = userProfile.getAccount()

    fun observeStore(): Observable<Store> = localPreferences.observeStore()

}