package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class ItmOrdersUseCase(
    private val userProfile: UserProfile,
    private val ordersPlacedRepository: OrdersPlacedRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository
) {
    fun getLastOrdersInProgressWithoutDetails(): Single<List<OrderPlaced>> {
        return Single.fromCallable {
            val accountId = userProfile.getAuthProfile()?.accountId
            if (accountId.isNullOrBlank()) {
                throw NoAccountFound()
            } else {
                accountId
            }
        }.flatMap {
            ordersPlacedRepository.placedOrders(
                accountId = it,
                withOnGoing = true,
                resultCount = 30,
                storeId = userLocalStoreRepository.getLocalStore()?.id
                    ?: ""
            )
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }
}
