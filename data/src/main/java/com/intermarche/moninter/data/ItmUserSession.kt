package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.account.signin.LegacySignInService
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.SignOut
import com.intermarche.moninter.domain.cart.ShoppingCart
import io.reactivex.Completable

class ItmUserSession(private val signInService: LegacySignInService,
                     private val onlinePreferences: OnlinePreferences,
                     private val authStateManager: AuthStateManager,
                     private val lifecycleSyncer: AppLifecycleSyncer,
                     private val shoppingCart: ShoppingCart) : UserSession {

    override fun signIn(email: String, password: String): Completable {
        return signInService.signIn(email = email, password = password)
    }

    override fun isSignedIn(): Boolean {
        return onlinePreferences.containsAccount()
    }

    override fun signOut(): Completable {
        return lifecycleSyncer.observeLifecycleEventResult()
                .filter { it is SignOut && it.isDone }
                .firstOrError()
                .toCompletable()
                .doOnComplete {
                    onlinePreferences.apply {
                        removeAccount()
                        removeAuthProfile()
                        removeLoyaltyStore()
                    }
                    authStateManager.removeAuthState()
                    shoppingCart.setItems(listOf())
                }


    }
}