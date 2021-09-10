package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedV2
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import io.reactivex.Single

class PagedOrderPlacedRepositoryImp(private val ordersPlacedApi: OrdersPlacedApi): PagedOrderPlacedRepository {
    override fun getNextPage(accountId: String, nextPage: Int, size: Int, catalogTypes: List<CatalogType>, orderStatus: List<String>?): Single<OrderPlacedPageResult> {
        return ordersPlacedApi.fetchPlacedOrderPage(accountId,
                OrderPlacedPageRequest(page = nextPage,
                        size = size,
                        catalogTypes = catalogTypes,
                        orderStatus = orderStatus)).map {
            it.toDomain()
        }
    }

    override fun getOrderInfos(customerID: String, subOrderId: String): Single<OrderPlacedV2Created> {
        return ordersPlacedApi.fetchMkpOrderDetailsOrderPage(customerID, subOrderId).map {
            (it.toDomain() as OrderPlacedV2Created?).let { it -> it }
        }
    }
}
