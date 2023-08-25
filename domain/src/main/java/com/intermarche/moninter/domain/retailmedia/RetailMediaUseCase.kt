package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import io.reactivex.Completable
import io.reactivex.Observable

interface RetailMediaUseCase {
    suspend fun fetchAdsQuadriptiqueHome(
        retailMediaRequest: RetailMediaRequest,
        storeId: String,
    ): Quadriptique?

    fun fetchAds(retailMediaRequest: List<RetailMediaRequest>): Observable<RetailMediaAdFormat>

    fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<Item>,
    ): Completable

    fun sendUrlsTag(urls: List<String?>): Completable
}

data class RetailMediaRequest(
    val firstCategoryId: String? = null,
    val secondCategoryId: String? = null,
    val thirdCategoryId: String? = null,
    val filterId: String? = null,
    val searchKeyword: String? = null,
    val userAgent: String? = null,
    val placementID: Int,
    val checkShopRedirection: Boolean = false,
)
