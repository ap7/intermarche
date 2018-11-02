package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer

// FIXME check real utility of this class VS defer responsibility to each component
class ItmUserSession(private val onlinePreferences: OnlinePreferences,
                     private val authStateManager: AuthStateManager,
                     private val shoppingCartSyncer: ShoppingCartSyncer) : UserSession {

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
        shoppingCartSyncer.clearData().subscribe()
    }
}