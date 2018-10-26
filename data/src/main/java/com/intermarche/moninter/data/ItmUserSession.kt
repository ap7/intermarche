package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.account.signin.LegacySignInService
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import io.reactivex.Completable

// FIXME check real utility of this class VS defer responsibility to each component
class ItmUserSession(private val onlinePreferences: OnlinePreferences,
                     private val authStateManager: AuthStateManager,
                     private val shoppingCart: ShoppingCart) : UserSession {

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
        shoppingCart.disconnect()
    }
}