package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.AdsRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import io.reactivex.Single

class AdsRepositoryImpl(val luckyCartApi: LuckyCartApi) : AdsRepository {

    private var storedEmplacements: AdsEmplacements? = null

    override fun getStoredEmplacements(): AdsEmplacements? {
        return storedEmplacements
    }

    override fun setStoredEmplacements(adsEmplacements: AdsEmplacements) {
        storedEmplacements = adsEmplacements
    }

    override fun getEmplacements(pdvId: String, optIn: Boolean): Single<AdsEmplacements> {
        return luckyCartApi.getEmplacements(pdvId, optIn)
    }

    override fun getAd(pageType: String, bannerId: String): Single<LuckyCartAd> {
        return luckyCartApi.getAd(pageType, bannerId)
    }

    override fun trackClick(compain: String, space: String, pdvId: String): Single<List<String>> {
        return luckyCartApi.trackClick(compain, space, pdvId)
    }
}