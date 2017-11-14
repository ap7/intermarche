package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import io.reactivex.Completable

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile) {

        fun signOut(): Completable {
        return userSession.signOut()
    }

    fun getAccount(): Account? {
        return userProfile.getAccount()
    }
}