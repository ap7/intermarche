package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.data.advertisement.luckycartevents.LuckyCartShopperEventsApi
import com.intermarche.moninter.data.advertisement.luckycartevents.toLuckyCartEvent
import com.intermarche.moninter.data.advertisement.luckycartshopperexperience.LuckyCartShopperExperienceApi
import com.intermarche.moninter.data.advertisement.luckycartshopperexperience.toDomain
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.AdvertisementProducts
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_CATEGORIES
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_DISCOUNT
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_HOME
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_SHOP
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartGameResponse
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Suppress("LongParameterList")
class LuckyCartRepositoryImpl(
    val luckyCartApi: LuckyCartApi,
    val luckyCartGameApi: LuckyCartGameApi,
    val onlinePreferences: OnlinePreferences,
    private val shopperEventsApi: LuckyCartShopperEventsApi,
    private val shopperExperienceApi: LuckyCartShopperExperienceApi,
    private val siteKey: String,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : LuckyCartRepository {

    companion object {
        private const val FALLBACK_USER_ID = "unknown"
        private const val LUCKY_CART_KEY_CATEGORIES = "banner_"
    }

    private var adsEmplacements: AdsEmplacements? = null
    private var lastStoreId: String? = null

    private fun getEmplacements(pdvId: String): Single<AdsEmplacements> {
        if (pdvId != lastStoreId && lastStoreId != null) {
            clear()
        }
        lastStoreId = pdvId
        return adsEmplacements?.run {
            Single.just(this)
        } ?: luckyCartApi.getEmplacements(getUserId(), pdvId, true).flatMap {
            adsEmplacements = it
            Single.just(it)
        }
    }

    override fun getAd(
        pdvId: String,
        pageType: LUCKY_CART_PAGE_TYPE,
        categoryId: String?
    ): Single<LuckyCartAd> {
        return getEmplacements(pdvId)
            .map {
                when (pageType) {
                    PAGE_HOME -> adsEmplacements?.homepage?.firstOrNull()
                        ?: throw Throwable("NO LuckyCart for ${pageType.pageName}")
                    PAGE_CATEGORIES -> it.categories?.firstOrNull { id -> id == "$LUCKY_CART_KEY_CATEGORIES$categoryId" }
                        ?: throw Throwable("NO LuckyCart for ${pageType.pageName} $categoryId")
                    PAGE_SHOP -> it.boutiques?.firstOrNull { id -> id == "$LUCKY_CART_KEY_CATEGORIES$categoryId" }
                        ?: throw Throwable("NO LuckyCart for ${pageType.pageName} $categoryId")
                    PAGE_DISCOUNT -> it.promotions?.firstOrNull()
                        ?: throw Throwable("NO LuckyCart for ${pageType.pageName}")
                }
            }.flatMap {
                luckyCartApi.getAd(getUserId(), pageType = pageType.pageName, it)
            }
    }

    override fun trackClick(
        campaign: String?,
        space: String?,
        pdvId: String
    ): Single<List<String>> {
        return if (!campaign.isNullOrBlank() && !space.isNullOrBlank()) luckyCartApi.trackClick(
            getUserId(),
            campaign,
            space,
            pdvId
        ) else Single.error<List<String>>(Throwable("Tracking error"))
    }

    override fun clear() {
        adsEmplacements = null
    }

    private fun getUserId(): String = onlinePreferences.getAuthProfile()?.accountId
        ?: FALLBACK_USER_ID

    override fun getGameAd(optInGame: Boolean): Single<LuckyCartGameResponse> {
        return Single.just(optInGame).flatMap {
            if (it) luckyCartGameApi.getGameAd(getUserId()) else Single.error(Throwable("LuckyCart GAME not enabled"))
        }
    }

    override suspend fun sendCart(
        userId: String,
        storeId: String,
        carts: SynchronizedItems.FilledSynchronizedItems
    ): Result<Unit> = withContext(backgroundDispatcher) {
        executeNoBodyApiResponse {
            shopperEventsApi.sendCart(
                carts.toLuckyCartEvent(
                    siteKey = siteKey,
                    userId = userId,
                    storeId = storeId
                )
            )
        }
    }

    override suspend fun getLastCallExperience(
        userId: String
    ): Result<AdvertisementProducts> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            shopperExperienceApi.getLastCallExperiences(siteKey, userId)
        }.mapCatching {
            it.toDomain() ?: throw NoDataAvailableException()
        }
    }
}
