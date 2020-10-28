package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.data.network.account.newsletter.LocalNewsletterOptionsStorage
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import timber.log.Timber

// FIXME check real utility of this class VS defer responsibility to each component
class ItmUserSession(private val onlinePreferences: OnlinePreferences,
                     private val authStateManager: AuthStateManager,
                     private val newsletterOptionsStorage: LocalNewsletterOptionsStorage,
                     private val shoppingCartSyncer: ShoppingCartSyncer,
                     private val userCacheService: UserCacheService) : UserSession {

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
        userCacheService.dropUserCache()
        newsletterOptionsStorage.localOptions = null
        authStateManager.removeAuthState()
        shoppingCartSyncer.clearData().subscribe({}, {
            Timber.e(it)
        })
    }
}
