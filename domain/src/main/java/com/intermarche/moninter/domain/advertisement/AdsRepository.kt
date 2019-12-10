package com.intermarche.moninter.domain.advertisement

import io.reactivex.Single

interface AdsRepository {

    fun getEmplacements(pdvId: String, optIn: Boolean): Single<AdsEmplacements>

    fun getAd(pageType: String, bannerId: String): Single<LuckyCartAd>

    fun trackClick(compain: String, space: String, pdvId: String): Single<List<String>>

    fun getStoredEmplacements(): AdsEmplacements?

    fun setStoredEmplacements(adsEmplacements: AdsEmplacements)
}