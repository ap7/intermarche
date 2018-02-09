package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.account.signin.SignInService
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import io.reactivex.Completable

class ItmUserSession(private val signInService: SignInService,
                     private val onlinePreferences: OnlinePreferences,
                     private val authStateManager: AuthStateManager,
                     private val syncer: NetworkShoppingCartSyncer,
                     private val shoppingCart: ShoppingCart) : UserSession {

    override fun signIn(email: String, password: String): Completable {
        return signInService.signIn(email = email, password = password)
                .doOnComplete { syncer.sync() }
    }

    override fun isSignedIn(): Boolean {
        return onlinePreferences.containsAccount()
    }

    override fun signOut() {
        onlinePreferences.apply {
            removeAccount()
            removeAuthProfile()
            removeLoyaltyStore()
        }
        authStateManager.removeAuthState()
        shoppingCart.setItems(listOf())
        syncer.flush()
    }
}