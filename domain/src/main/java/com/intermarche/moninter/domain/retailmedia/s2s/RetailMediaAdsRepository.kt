package com.intermarche.moninter.domain.retailmedia.s2s

import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest

interface RetailMediaAdsRepository {

    suspend fun fetchAdsQuadriptiqueHome(
        storeId: String,
        retailMediaRequest: RetailMediaRequest,
    ): Result<Quadriptique?>

    suspend fun fetchAds(
        storeId: String,
        retailMediaRequest: List<RetailMediaRequest>,
    ): Result<List<RetailMediaAdFormat>>
}
