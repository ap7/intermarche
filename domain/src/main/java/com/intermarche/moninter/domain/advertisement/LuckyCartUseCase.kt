package com.intermarche.moninter.domain.advertisement

import android.annotation.SuppressLint
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import timber.log.Timber

class LuckyCartUseCase(
    private val luckyCartRepository: LuckyCartRepository,
    private val storesManager: UserStoresManager
) {

    fun getLuckyCartAd(pageType: LUCKY_CART_PAGE_TYPE, categoryId: String?): Single<LuckyCartAd> {
        return if (DidomiFeatureFlipping.luckyCartEnabled) {
            storesManager.getStoreOrError()
                .flatMap {
                    luckyCartRepository.getAd(
                        pdvId = it.id,
                        pageType = pageType,
                        categoryId = categoryId
                    )
                }
        } else {
            Single.error(Throwable("LuckyCart disabled"))
        }
    }

    fun getGameBanner(): Single<LuckyCartGameAd> {
        return if (FeatureFlippingConfig.isLuckycartBannerEnabled() && DidomiFeatureFlipping.luckyCartEnabled) {
            luckyCartRepository.getGameAd(DidomiFeatureFlipping.luckyCartEnabled).map {
                if (it.imageUrl != null && it.gameUrl != null) {
                    LuckyCartGameAd(it.imageUrl, it.gameUrl)
                } else {
                    throw Exception()
                }
            }
        } else {
            Single.error(Throwable("FF is disabled"))
        }
    }

    @SuppressLint("CheckResult")
    fun trackClick(luckyCartAd: LuckyCartAd) {
        storesManager.getStoreOrError()
            .flatMap { store ->
                luckyCartRepository.trackClick(luckyCartAd.campaign, luckyCartAd.space, store.id)
            }
            .subscribeOn(ItmSchedulers.io())
            .subscribe({
                Timber.d("Lucky cart track click ")
            }, {
                Timber.e(it.toString())
            })
    }

    fun clear() {
        luckyCartRepository.clear()
    }
}

@Keep
enum class LUCKY_CART_PAGE_TYPE(val pageName: String) {
    PAGE_HOME("homepage"),
    PAGE_CATEGORIES("categories"),
    PAGE_SHOP("boutiques"),
    PAGE_DISCOUNT("promotions"),
}
