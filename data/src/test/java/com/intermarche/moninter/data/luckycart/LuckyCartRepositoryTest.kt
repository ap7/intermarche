package com.intermarche.moninter.data.luckycart

import com.intermarche.moninter.data.advertisement.LuckyCartApi
import com.intermarche.moninter.data.advertisement.LuckyCartGameApi
import com.intermarche.moninter.data.advertisement.LuckyCartRepositoryImpl
import com.intermarche.moninter.data.advertisement.luckycartevents.LuckyCartShopperEventsApi
import com.intermarche.moninter.data.advertisement.luckycartshopperexperience.LuckyCartShopperExperienceApi
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartPageType
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.twice
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LuckyCartRepositoryTest {
    @Mock
    lateinit var adsApi: LuckyCartApi

    @Mock
    lateinit var gameApi: LuckyCartGameApi

    @Mock lateinit var shopperEventsApi: LuckyCartShopperEventsApi

    @Mock lateinit var shopperExperienceApi: LuckyCartShopperExperienceApi

    @Mock
    lateinit var preferences: OnlinePreferences

    val siteKey = "LuckyCartSiteKey"

    @Test
    fun should_update_emplacement_after_change_store() {
        val repository = LuckyCartRepositoryImpl(
            adsApi,
            gameApi,
            preferences,
            shopperEventsApi,
            shopperExperienceApi,
            siteKey,
        )
        given(preferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
        val adsEmplacementsStore1 = AdsEmplacements(
            homepage = emptyList(),
            boutiques = emptyList(),
            categories = emptyList(),
            promotions = emptyList(),
        )
        val adsEmplacementsStore2 = AdsEmplacements(
            homepage = listOf("home"),
            boutiques = emptyList(),
            categories = emptyList(),
            promotions = emptyList(),
        )
        val luckyCartAdExpected = LuckyCartAd(null, "test", imageUrl = "test", null, null)
        given(
            repository.luckyCartApi.getEmplacements(
                "accountId",
                "01309",
                true,
            ),
        ).willReturn(Single.just(adsEmplacementsStore1))
        given(
            repository.luckyCartApi.getEmplacements(
                "accountId",
                "01308",
                true,
            ),
        ).willReturn(Single.just(adsEmplacementsStore2))
        given(
            repository.luckyCartApi.getAd(
                "accountId",
                LuckyCartPageType.PAGE_HOME.pageName,
                "home",
            ),
        ).willReturn(Single.just(luckyCartAdExpected))

        repository.getAd(pdvId = "01309", LuckyCartPageType.PAGE_HOME, categoryId = null).test()
            .assertError {
                repository.getAd("01308", LuckyCartPageType.PAGE_HOME, categoryId = null)
                    .flatMap {
                        repository.getAd("01308", LuckyCartPageType.PAGE_HOME, categoryId = null)
                    }.test()
                    .assertOf {
                        Mockito.verify(adsApi, twice()).getEmplacements(any(), any(), eq(true))
                        it.assertValue {
                            it == luckyCartAdExpected
                        }
                    }
                true
            }
    }

    @Test
    fun should_get_emplacement_for_category() {
        val repository = LuckyCartRepositoryImpl(
            adsApi,
            gameApi,
            preferences,
            shopperEventsApi,
            shopperExperienceApi,
            siteKey,
        )
        given(preferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
        val adsEmplacementsStore = AdsEmplacements(
            homepage = listOf("home"),
            boutiques = emptyList(),
            categories = listOf("banner_1234"),
            promotions = emptyList(),
        )
        val luckyCartAdExpected = LuckyCartAd(null, "test", imageUrl = "test", null, null)
        given(
            repository.luckyCartApi.getEmplacements(
                "accountId",
                "01308",
                true,
            ),
        ).willReturn(Single.just(adsEmplacementsStore))
        given(
            repository.luckyCartApi.getAd(
                "accountId",
                LuckyCartPageType.PAGE_CATEGORIES.pageName,
                "banner_1234",
            ),
        ).willReturn(Single.just(luckyCartAdExpected))

        repository.getAd(pdvId = "01308", LuckyCartPageType.PAGE_CATEGORIES, categoryId = "1234")
            .test()
            .assertOf {
                it.assertValue {
                    it == luckyCartAdExpected
                }
            }
    }

    @Test
    fun should_get_emplacement_for_shop() {
        val repository = LuckyCartRepositoryImpl(
            adsApi,
            gameApi,
            preferences,
            shopperEventsApi,
            shopperExperienceApi,
            siteKey,
        )
        given(preferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
        val adsEmplacementsStore = AdsEmplacements(
            homepage = listOf("home"),
            categories = listOf("banner_1235"),
            boutiques = listOf("banner_1234"),
            promotions = listOf("promotion"),
        )
        val luckyCartAdExpected = LuckyCartAd(null, "test", imageUrl = "test", null, null)
        given(
            repository.luckyCartApi.getEmplacements(
                "accountId",
                "01308",
                true,
            ),
        ).willReturn(Single.just(adsEmplacementsStore))
        given(
            repository.luckyCartApi.getAd(
                "accountId",
                LuckyCartPageType.PAGE_SHOP.pageName,
                "banner_1234",
            ),
        ).willReturn(Single.just(luckyCartAdExpected))

        repository.getAd(pdvId = "01308", LuckyCartPageType.PAGE_SHOP, categoryId = "1234")
            .test()
            .assertOf {
                it.assertValue {
                    it == luckyCartAdExpected
                }
            }
    }

    @Test
    fun should_get_emplacement_for_discount() {
        val repository = LuckyCartRepositoryImpl(
            adsApi,
            gameApi,
            preferences,
            shopperEventsApi,
            shopperExperienceApi,
            siteKey,
        )
        given(preferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
        val adsEmplacementsStore = AdsEmplacements(
            homepage = listOf("home"),
            boutiques = emptyList(),
            categories = listOf("banner_1234"),
            promotions = listOf("promotion"),
        )
        val luckyCartAdExpected = LuckyCartAd(null, "test", imageUrl = "test", null, null)
        given(
            repository.luckyCartApi.getEmplacements(
                "accountId",
                "01308",
                true,
            ),
        ).willReturn(Single.just(adsEmplacementsStore))
        given(
            repository.luckyCartApi.getAd(
                "accountId",
                LuckyCartPageType.PAGE_DISCOUNT.pageName,
                "promotion",
            ),
        ).willReturn(Single.just(luckyCartAdExpected))

        repository.getAd(pdvId = "01308", LuckyCartPageType.PAGE_DISCOUNT, categoryId = null)
            .test()
            .assertOf {
                it.assertValue {
                    it == luckyCartAdExpected
                }
            }
    }
}
