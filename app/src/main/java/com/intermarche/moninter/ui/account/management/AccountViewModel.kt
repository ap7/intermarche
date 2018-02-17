package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import io.reactivex.Completable

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val appLifecycleSyncer: AppLifecycleSyncer,
                       private val itmConnectProvider: ItmConnectProvider) {

    fun signOut(): Completable {
        appLifecycleSyncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignOut())
        return userSession.signOut()
    }

    fun getAccount(): Account? = userProfile.getAccount()

    fun getEndSessionUrl() = itmConnectProvider.authStateManager.getEndSessionUrl()
}