package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.CatalogType.MKP
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import io.reactivex.Single
import java.io.InputStream

class OrderPlacedPageUseCase(
    private val mkpOrdersRepository: PagedOrderPlacedRepository,
    private val userProfile: UserProfile,
) {

    fun getNextPage(
        page: Int,
        size: Int = 100,
        catalogType: List<CatalogType> = listOf(MKP),
        orderStatus: List<String>? = null,
    ): Single<OrderPlacedPageResult> {
        return userProfile.getAuthProfile()?.accountId?.let {
            mkpOrdersRepository.getNextPage(it, page, size, catalogType, orderStatus)
        } ?: Single.error(NoAccountFound())
    }

    suspend fun getOrderMkpDetails(subOrderId: String, days: String): Result<OrderPlacedV2Created> {
        return userProfile.getAuthProfile()?.accountId?.let {
            mkpOrdersRepository.getOrderInfos(it, subOrderId, days)
        } ?: Result.failure(NoAccountFound())
    }

    suspend fun cancelMkpOrder(order: OrderPlacedV2Created): Result<Unit> {
        return userProfile.getAuthProfile()?.accountId?.let {
            mkpOrdersRepository.cancelMkpOrder(it, order.id, order.items)
        } ?: Result.failure(NoAccountFound())
    }

    suspend fun downloadInvoice(orderId: String, invoiceId: String): Result<InputStream> =
        userProfile.getAuthProfile()?.accountId?.let {
            mkpOrdersRepository.downloadMkpInvoice(it, orderId, invoiceId)
        } ?: Result.failure(NoAccountFound())

    suspend fun confirmOrderReception(subOrderId: String): Result<Unit> =
        userProfile.getAuthProfile()?.accountId?.let {
            mkpOrdersRepository.confirmOrderReception(it, subOrderId)
        } ?: Result.failure(NoAccountFound())
}
