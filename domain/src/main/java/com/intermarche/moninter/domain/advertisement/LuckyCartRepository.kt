package com.intermarche.moninter.domain.advertisement

import io.reactivex.Single


interface LuckyCartRepository : AdsRepository {
    fun getEmplacements(pdvId: String, optIn: Boolean): Single<AdsEmplacements>

    fun getAd(pageType: String, bannerId: String): Single<LuckyCartAd>

    fun trackClick(campaign: String, space: String, pdvId: String): Single<List<String>>

    fun saveAd(pageType: String, ad: LuckyCartAd)

    fun getSavedAd(pageType: String) : LuckyCartAd?
}