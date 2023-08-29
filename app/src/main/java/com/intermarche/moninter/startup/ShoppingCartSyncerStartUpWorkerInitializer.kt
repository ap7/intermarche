package com.intermarche.moninter.startup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.app.data.ShoppingCartSyncerStartUpWorker
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import javax.inject.Inject

class ShoppingCartSyncerStartUpWorkerInitializer : Initializer<ShoppingCartSyncerStartUpWorker> {
    @Inject
    lateinit var syncer: ShoppingCartSyncer
    override fun create(context: Context): ShoppingCartSyncerStartUpWorker {
        DaggerComponentInjector.appComponent().inject(this)
        return ShoppingCartSyncerStartUpWorker(syncer)
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }
}
