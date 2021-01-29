package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.newcart.toSynchronizedItems
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.ShoppingCartNotSynced
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.newcheckout.DeliveriesRepository
import io.reactivex.Single

class DeliveriesRepositoryImpl(private val checkoutTunnelApi: CheckoutTunnelApi,
                               private val shoppingCartRepository: ShoppingCartRepository,
                               private val onlinePreferences: OnlinePreferences,
                               private val gson: Gson) : DeliveriesRepository {

    override fun getDeliveries(storeId: String): Single<FilledSynchronizedItems> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId
        return rcId?.let { customerId ->
            shoppingCartRepository.getElementsForSync(true)
                    .flatMap {
                        if (it.snapshot == null) {
                            Single.error(ShoppingCartNotSynced())
                        } else {
                            checkoutTunnelApi.getDeliveries(customerId = customerId, request = it.snapshot.toJson(storeId, gson))
                        }
                    }
                    .map { it.toSynchronizedItems() }
                    .doOnError { error ->
                        if (error is ShoppingCartConflictFoundException) {
                            error.synchronizedItems.let {
                                shoppingCartRepository.setSnapshotAfterSync(emptyList(), it, true)
                            }
                        }
                    }
        } ?: Single.error(Throwable("no account found"))
    }
}