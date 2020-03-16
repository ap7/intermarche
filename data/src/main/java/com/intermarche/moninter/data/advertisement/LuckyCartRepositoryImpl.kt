package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartGameResponse
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.Single

class LuckyCartRepositoryImpl(val luckyCartApi: LuckyCartApi, val luckyCartGameApi: LuckyCartGameApi, val onlinePreferences: OnlinePreferences) : LuckyCartRepository {

    companion object {
        private const val FALLBACK_USER_ID = "unknown"
    }

    private var adsEmplacements: AdsEmplacements? = null

    override fun getEmplacements(pdvId: String, optIn: Boolean): Single<AdsEmplacements> {

        return adsEmplacements?.run {
            Single.just(this)
        } ?: luckyCartApi.getEmplacements(getUserId(), pdvId, optIn).flatMap {
            adsEmplacements = it
            Single.just(it)
        }
    }

    override fun getAd(pageType: String, bannerId: String): Single<LuckyCartAd> {
        return luckyCartApi.getAd(getUserId(), pageType, bannerId)
    }

    override fun trackClick(campaign: String, space: String, pdvId: String): Single<List<String>> {
        return luckyCartApi.trackClick(getUserId(), campaign, space, pdvId)
    }

    override fun clear() {
        adsEmplacements = null
    }

    private fun getUserId(): String = onlinePreferences.getAuthProfile()?.accountId
            ?: FALLBACK_USER_ID


    override fun getGameAd(orderId: String): Single<LuckyCartGameResponse> {
        return luckyCartGameApi.getGameAd(orderId)
    }

}
