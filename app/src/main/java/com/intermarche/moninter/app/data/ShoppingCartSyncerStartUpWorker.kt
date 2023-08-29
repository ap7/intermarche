package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.startup.StartAppWorker

class ShoppingCartSyncerStartUpWorker(val shoppingCartSyncer: ShoppingCartSyncer) :
    StartAppWorker() {
    override fun startupWork() {
        shoppingCartSyncer.initialize()
    }

    override fun clear() {
        // NOTHING TO DO
    }
}
