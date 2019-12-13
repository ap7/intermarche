package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.Single

class LuckyCartRepositoryImpl(val luckyCartApi: LuckyCartApi) : LuckyCartRepository {

    override fun getEmplacements(pdvId: String, optIn: Boolean): Single<AdsEmplacements> {
        return luckyCartApi.getEmplacements(pdvId, optIn)
    }

    override fun getAd(pageType: String, bannerId: String): Single<LuckyCartAd> {
        return luckyCartApi.getAd(pageType, bannerId)
    }

    override fun trackClick(campaign: String, space: String, pdvId: String): Single<List<String>> {
        return luckyCartApi.trackClick(campaign, space, pdvId)
    }
}