package com.intermarche.moninter.domain.retailmedia

import io.reactivex.Observable

interface RetailMediaUseCase {
    suspend fun fetchAdsQuadriptiqueHome(
        retailMediaRequest: RetailMediaRequest,
        storeId: String,
    ): Quadriptique?

    fun fetchAds(retailMediaRequest: List<RetailMediaRequest>): Observable<RetailMediaAdFormat>
}

data class RetailMediaRequest(
    val firstCategoryId: String? = null,
    val secondCategoryId: String? = null,
    val thirdCategoryId: String? = null,
    val filterId: String? = null,
    val searchKeyword: String? = null,
    val userAgent: String? = null,
    val placementID: Int,
)
