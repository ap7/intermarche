package com.intermarche.moninter.domain.luckycart

import android.content.SharedPreferences
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class LuckyCartUseCaseTest {
    @Mock
    lateinit var luckyCartRepository: LuckyCartRepository

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var mockPrefs: SharedPreferences

    @Before
    fun setup() {
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getDidomiId(), false)).willReturn(true)
        FeatureFlippingLocal.init(mockPrefs)
    }

    @Test
    fun should_have_no_ads_when_optin_off() {
        DidomiFeatureFlipping.luckyCartEnabled = false
        val useCase = LuckyCartUseCase(luckyCartRepository, storesManager)
        useCase.getLuckyCartAd(LUCKY_CART_PAGE_TYPE.PAGE_HOME, null).test().assertOf {
            Mockito.verify(luckyCartRepository, never()).getAd(any(), any(), any())
        }
    }

    @Test
    fun should_interact_with_repository_when_optin_on() {
        DidomiFeatureFlipping.luckyCartEnabled = true
        val useCase = LuckyCartUseCase(luckyCartRepository, storesManager)
        given(storesManager.getStoreOrError()).willReturn(Single.just(Data.store.copy(id = "01039")))
        useCase.getLuckyCartAd(LUCKY_CART_PAGE_TYPE.PAGE_HOME, null).test().assertOf {
            Mockito.verify(luckyCartRepository, once())
                .getAd(eq("01039"), eq(LUCKY_CART_PAGE_TYPE.PAGE_HOME), any())
        }
    }
}
