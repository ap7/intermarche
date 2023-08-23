package com.intermarche.moninter.domain.product.details

import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.Tracking
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

interface ProductDetailsRepository {

    @Suppress("LongParameterList")
    fun getProductDetails(
        storeId: String,
        productId: String,
        isMarketPlace: Boolean = false,
        scoreLevels: List<ScoreLevel> = emptyList(),
        considerStock: Boolean = false,
        tracking: Tracking? = null,
        itemId: String? = null,
        sponsorShipTag: String? = null,
    ): Single<Optional<ProductDetails>>

    fun getAdditiveDetails(ids: String): Single<List<AdditiveDetail>>
}
