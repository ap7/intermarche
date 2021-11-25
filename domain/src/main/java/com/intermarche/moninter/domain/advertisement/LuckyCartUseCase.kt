package com.intermarche.moninter.domain.advertisement

import com.intermarche.moninter.domain.ConsentDeniedException
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import java.lang.Exception

class LuckyCartUseCase(private val luckyCartRepository: LuckyCartRepository) {

    fun getShopBanner(pdvId: String, shopId: String): Single<LuckyCartAd> {
        return luckyCartRepository.getEmplacements(pdvId = pdvId, optIn = true)
                .flatMap { adsEmplacements ->
                    val bannerId = "banner_$shopId"
                    if (adsEmplacements.boutiques?.firstOrNull { it == bannerId }.isNullOrBlank()) {
                        Single.error(Throwable("not a lucky cart banner"))
                    } else {
                        luckyCartRepository.getAd(AdsEmplacements.PAGE_BOUTIQUES, bannerId)
                    }
                }
    }

    fun getGameBanner(): Single<Banner> {
        return if (FeatureFlippingConfig.isLuckycartBannerEnabled()
            && DidomiFeatureFlipping.luckyCartEnabled) {
            luckyCartRepository.getGameAd().map {
                if (it.imageUrl != null && it.gameUrl != null) {
                    Banner(it.imageUrl, it.gameUrl)
                } else {
                    throw Exception()
                }
            }
        } else {
            Single.error(ConsentDeniedException())
        }
    }
}