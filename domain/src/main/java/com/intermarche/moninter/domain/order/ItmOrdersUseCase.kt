package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.user.NoLocalStoreIdFound
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import java.io.InputStream

class ItmOrdersUseCase(
    private val userProfile: UserProfile,
    private val ordersPlacedRepository: OrdersPlacedRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository,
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
                    ?: "",
            )
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getItmOrdersForSelectedMonths(numberOfMonths: Int = 3): Single<List<OrderPlaced>> {
        return Single.zip(
            getAccountId(),
            getLocalStoreId(),
            BiFunction { accountId, storeId ->
                Pair(accountId, storeId)
            },
        ).flatMap {
            ordersPlacedRepository.placedOrders(
                accountId = it.first,
                withOnGoing = true,
                withFulfilled = true,
                withProductDetails = false,
                withStoreDetails = true,
                withBillingAddress = false,
                resultCount = 100,
                storeId = it.second,
                numberOfMonths = numberOfMonths,
            )
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getItmOrdersForSelectedYear(year: Int): Single<List<OrderPlaced>> {
        return Single.zip(
            getAccountId(),
            getLocalStoreId(),
            BiFunction { accountId, storeId ->
                Pair(accountId, storeId)
            },
        ).flatMap {
            ordersPlacedRepository.placedOrders(
                accountId = it.first,
                withOnGoing = true,
                withFulfilled = true,
                withProductDetails = false,
                withStoreDetails = true,
                withBillingAddress = false,
                resultCount = 100,
                storeId = it.second,
                year = year,
            )
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    suspend fun getOrderDetail(orderId: String) = userProfile.getAuthProfile()?.accountId?.let {
        ordersPlacedRepository.getItmOrderDetail(
            orderId = orderId,
            accountId = it,
            storeId = userLocalStoreRepository.getLocalStore()?.id
                ?: "",
        )
    } ?: Result.failure(NoAccountFound())

    fun cancelOrder(orderId: String): Completable {
        return userProfile.getAuthProfile()?.accountId?.let {
            ordersPlacedRepository.cancelOrder(
                accountId = it,
                orderNumber = orderId,
            )
        } ?: Completable.error(NoAccountFound())
    }

    suspend fun downloadInvoice(invoiceUrl: String): Result<InputStream> =
        ordersPlacedRepository.downloadInvoice(invoiceUrl)

    private fun getAccountId() = Single.fromCallable {
        val accountId = userProfile.getAuthProfile()?.accountId
        if (accountId.isNullOrBlank()) {
            throw NoAccountFound()
        } else {
            accountId
        }
    }

    private fun getLocalStoreId() = Single.fromCallable {
        val storeId = userLocalStoreRepository.getLocalStore()?.id
        if (storeId.isNullOrBlank()) {
            throw NoLocalStoreIdFound()
        } else {
            storeId
        }
    }

    fun isUserProfessional() = userProfile.getAccount()?.isPro ?: false
}
