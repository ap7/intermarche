package com.intermarche.moninter.domain.advertisement

import io.reactivex.Single

interface LuckyCartRepository : AdsRepository {

    fun getAd(
        pdvId: String,
        pageType: LUCKY_CART_PAGE_TYPE,
        categoryId: String?
    ): Single<LuckyCartAd>

    fun trackClick(campaign: String?, space: String?, pdvId: String): Single<List<String>>

    fun getGameAd(optInGame: Boolean): Single<LuckyCartGameResponse>
}
