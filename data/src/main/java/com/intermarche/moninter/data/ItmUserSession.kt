package com.intermarche.moninter.data

import com.intermarche.moninter.data.network.account.SignInService
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SyncerEvent.TriggerSyncEvent
import io.reactivex.Completable
import io.reactivex.rxkotlin.toSingle

class ItmUserSession(private val signInService: SignInService,
                     private val onlinePreferences: OnlinePreferences,
                     private val syncer: NetworkShoppingCartSyncer,
                     private val shoppingCart: ShoppingCart) : UserSession {

    override fun signIn(email: String, password: String): Completable {
        return signInService.signIn(email = email, password = password)
                .doOnComplete { syncer.newEvent(TriggerSyncEvent) }
    }

    override fun isLoggedIn(): Boolean {
        return onlinePreferences.containsAccount()
    }

    override fun signOut(): Completable {
        return syncer.observeSynchronizedItems()
                .toSingle()
                .doFinally {
                    onlinePreferences.apply {
                        removeAccount()
                        removeAuthProfile()
                        removeLoyaltyStore()
                    }
                    shoppingCart.setItems(listOf())
                    syncer.flush()
                }.toCompletable()
    }
}