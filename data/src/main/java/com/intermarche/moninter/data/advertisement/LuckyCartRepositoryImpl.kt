package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.Single

class LuckyCartRepositoryImpl(val luckyCartApi: LuckyCartApi) : LuckyCartRepository {

    private val ads = mutableMapOf<String, LuckyCartAd>()

    override fun getEmplacements(pdvId: String, optIn: Boolean): Single<AdsEmplacements> {
        return luckyCartApi.getEmplacements(pdvId, optIn)
    }

    override fun getAd(pageType: String, bannerId: String): Single<LuckyCartAd> {
        return luckyCartApi.getAd(pageType, bannerId)
    }

    override fun trackClick(campaign: String, space: String, pdvId: String): Single<List<String>> {
        return luckyCartApi.trackClick(campaign, space, pdvId)
    }

    override fun saveAd(pageType: String, ad: LuckyCartAd) {
        ads.put(pageType, ad)
    }

    override fun getSavedAd(pageType: String): LuckyCartAd? {
        return ads[pageType]
    }

    override fun clear() {
        ads.clear()
    }

}