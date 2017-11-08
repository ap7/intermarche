package com.intermarche.moninter.core

import com.intermarche.moninter.data.network.account.SignInService
import com.intermarche.moninter.domain.OnlinePreferences
import io.reactivex.Completable

class UserSession(private val signInService: SignInService,
                  private val onlinePreferences: OnlinePreferences) : OnlinePreferences by onlinePreferences {

    fun signIn(email: String, password: String): Completable {
        return signInService.signIn(email = email,
                                    password = password)
    }

    fun isLoggedIn(): Boolean {
        return onlinePreferences.containsAccount()
    }

    fun signOut() {
        onlinePreferences.apply {
            removeAccount()
            removeAuthProfile()
            removeLoyaltyStore()
        }
    }
}