package com.intermarche.moninter.domain.checkout.newcheckout

import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import io.reactivex.Single

interface DeliveriesRepository {
    fun getDeliveries(storeId: String): Single<FilledSynchronizedItems>
}
