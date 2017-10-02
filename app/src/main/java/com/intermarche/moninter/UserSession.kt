package com.intermarche.moninter

import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.network.account.SignInService
import io.reactivex.Completable

class UserSession(private val signInService: SignInService,
                  private val onlinePreferences: OnlinePreferences) {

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