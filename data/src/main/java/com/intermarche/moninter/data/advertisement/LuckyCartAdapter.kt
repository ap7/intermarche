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

                return fetchBanner(pdv, type, params.getBoolean(AdsFactory.KEY_RELOAD, false))
            }
        }
        return Single.error(Exception("insufficient params"))

    }

    private fun fetchBanner(pdvId: String, pageType: String, reload: Boolean): Single<Banner> {

        if (!reload) {
            luckyCartRepository.getSavedAd(pageType)?.let {
                return Single.just(LuckyCartBanner(luckyCartRepository, pdvId, it))
            }
        } else {
            luckyCartRepository.clear()
        }

        return luckyCartRepository.getEmplacements(pdvId, true)
                .flatMap { adsEmplacement ->
                    when (pageType) {
                        AdsEmplacements.PAGE_HOME -> fetchLuckyCartData(adsEmplacement.homepage, pageType)
                        AdsEmplacements.PAGE_PROMOTIONS -> fetchLuckyCartData(adsEmplacement.promotions, pageType)
                        else -> Single.error(Exception("unknown type"))
                    }
                }
                .flatMap {
                    luckyCartRepository.saveAd(pageType, it)
                    Single.just(LuckyCartBanner(luckyCartRepository, pdvId, it))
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
}
