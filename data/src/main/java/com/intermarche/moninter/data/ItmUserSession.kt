package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.data.network.account.newsletter.LocalNewsletterOptionsStorage
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.auth.AuthStateRepository
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import timber.log.Timber

class ItmUserSession(
    private val onlinePreferences: OnlinePreferences,
    private val authStateManager: AuthStateRepository,
    private val newsletterOptionsStorage: LocalNewsletterOptionsStorage,
    private val shoppingCartSyncer: ShoppingCartSyncer,
    private val userCacheService: UserCacheService,
) : UserSession {

    override fun isSignedIn(): Boolean {
        return onlinePreferences.containsAccount()
    }

    override fun signOut() {
        onlinePreferences.apply {
            removeAccount()
            removeAuthProfile()
            removeLoyaltyStore()
            removeStockChanged()
        }
        authStateManager.removeAuthState()
        userCacheService.dropUserCache()
        newsletterOptionsStorage.localOptions = null
        shoppingCartSyncer.clearData().subscribe({}, {
            Timber.e(it)
        })
    }

    override fun isAccountMinimal(): Boolean {
        return onlinePreferences.getAccount()?.isMinimal == true
    }
}
