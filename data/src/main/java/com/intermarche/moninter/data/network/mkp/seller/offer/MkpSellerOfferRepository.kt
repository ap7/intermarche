package com.intermarche.moninter.data.network.mkp.seller.offer

import com.intermarche.moninter.data.network.mkp.seller.offer.data.toSellerOffersRequestJson
import com.intermarche.moninter.data.network.product.search.toProductList
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.BaseProductListRepository
import io.reactivex.Single

class MkpSellerOfferRepository(
    private val sellerProductApi: MkpSellerProductApi,
) : BaseProductListRepository {

    override fun getProductByQuery(
        storeId: String,
        query: Query,
        withCache: Boolean,
    ): Single<ProductList> {
        return sellerProductApi.fetchSellerOffers(
            storeId = storeId,
            shopId = query.shopCategory!!.shopId,
            body = query.toSellerOffersRequestJson(),
        ).map {
            it.toProductList()
        }
    }
}
