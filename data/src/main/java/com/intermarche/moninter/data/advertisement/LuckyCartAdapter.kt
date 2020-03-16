package com.intermarche.moninter.data.advertisement

import android.os.Bundle
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.Single
import java.lang.Exception

class LuckyCartAdapter(val luckyCartRepository: LuckyCartRepository)
    : AdsAdapter() {


    override fun loadBanner(params: Bundle): Single<Banner> {

        params.getString(AdsFactory.KEY_PDV_ID, null)?.let { pdv ->
            params.getString(AdsFactory.KEY_PAGE, null)?.let { type ->

                return fetchBanner(pdv, type)
            }
        }

        params.getString(AdsFactory.LUCKY_GAME_ORDER_ID, null)?.let {
            return fetchBanner(it)
        }

        return Single.error(Exception("insufficient params"))

    }

    private fun fetchBanner(orderId: String): Single<Banner> {
        return luckyCartRepository.getGameAd(orderId).flatMap {
            Single.just(LuckyCartBanner(it))
        }
    }

    private fun fetchBanner(pdvId: String, pageType: String): Single<Banner> {

        return luckyCartRepository.getEmplacements(pdvId, true)
                .flatMap { adsEmplacement ->
                    getAd(pageType, pdvId, adsEmplacement)
                }
                .flatMap {
                    Single.just(LuckyCartBanner(luckyCartRepository, pdvId, it))
                }
    }

    private fun getAd(pageType: String, pdvId: String, adsEmplacement: AdsEmplacements): Single<LuckyCartAd> {
        return when (pageType) {
            AdsEmplacements.PAGE_HOME -> fetchLuckyCartData(adsEmplacement.homepage, pageType)
            AdsEmplacements.PAGE_PROMOTIONS -> fetchLuckyCartData(adsEmplacement.promotions, pageType)
            AdsEmplacements.PAGE_CATEGORIES -> {
                adsEmplacement.categories?.let {
                    for (bannerId in it) {
                        if (bannerId.contains(pdvId)) {
                            return fetchLuckyCartData(listOf(bannerId), pageType)
                        }
                    }
                }
                Single.error(Exception("no ads for category"))
            }
            else -> Single.error(Exception("unknown type"))
        }
    }

    private fun fetchLuckyCartData(emplacement: List<String>?, pageType: String): Single<LuckyCartAd> {

        return emplacement?.run {
            if (isNotEmpty()) {
                luckyCartRepository.getAd(pageType, get(0))
            } else {
                Single.error(Exception("No ads"))
            }
        } ?: Single.error(Exception("No ads"))
    }

    override fun clear() {
        luckyCartRepository.clear()
    }
}
