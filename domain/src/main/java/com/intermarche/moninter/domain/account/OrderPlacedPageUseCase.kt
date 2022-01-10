package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.CatalogType.MKP
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import io.reactivex.Completable
import io.reactivex.Single

class OrderPlacedPageUseCase(
    private val pagedOrderPlacedRepository: PagedOrderPlacedRepository,
    private val userProfile: UserProfile
) {

    fun getNextPage(
        page: Int,
        size: Int = 100,
        catalogType: List<CatalogType> = listOf(MKP),
        orderStatus: List<String>? = null
    ): Single<OrderPlacedPageResult> {
        return userProfile.getAuthProfile()?.accountId?.let {
            pagedOrderPlacedRepository.getNextPage(it, page, size, catalogType, orderStatus)
        } ?: Single.error(NoAccountFound())
    }

    fun getOrderMkpDetails(subOrderId: String, days: String): Single<OrderPlacedV2Created> {
        return userProfile.getAuthProfile()?.accountId?.let {
            pagedOrderPlacedRepository.getOrderInfos(it, subOrderId, days)
        } ?: Single.error(NoAccountFound())
    }

    fun cancelMkpOrder(order: OrderPlacedV2Created): Completable {
        return userProfile.getAuthProfile()?.accountId?.let {
            pagedOrderPlacedRepository.cancelMkpOrder(it, order.id, order.items)
        } ?: Completable.error(NoAccountFound())
    }
}
