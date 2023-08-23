package com.intermarche.moninter.data.network.shopAnimations

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.shopAnimations.ActionTypeJson.SHOP
import com.intermarche.moninter.data.network.shopAnimations.ActionTypeUrlJson.JACKPOT_URL
import com.intermarche.moninter.data.network.shopAnimations.AnimationTypeJson.CONTENT
import com.intermarche.moninter.data.network.shopAnimations.ImageTypeJson.BACKGROUND
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationsNetworkRepository.Companion.HOME_ANIMATIONS_CACHE_KEY
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImage
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ShopAnimationsNetworkRepositoryTest {

    @Mock
    private lateinit var shopAnimationApi: ShopAnimationsApi

    @Mock
    private lateinit var homeShopAnimationCache: Cache<Array<ShopAnimation>>
    private val shopAnimationsNetworkRepository: ShopAnimationsNetworkRepository by lazy {
        ShopAnimationsNetworkRepository(shopAnimationApi, homeShopAnimationCache)
    }

    @Test
    fun should_get_home_shopAnimations() {
        // Given
        val shopAnimationsJson = shopAnimationsJson()
        val shopAnimation1 = shopAnimation()
        given(shopAnimationApi.getHomeShopAnimations(eq("pdvId"))).willReturn(
            Single.just(
                shopAnimationsJson,
            ),
        )

        // When
        val test = shopAnimationsNetworkRepository.getHomeShopAnimations("pdvId").test()

        // Then
        verify(shopAnimationApi).getHomeShopAnimations(eq("pdvId"))
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValue(listOf(shopAnimation1))
    }

    @Test
    fun should_get_home_shopAnimations_from_cache_when_has_cache() {
        // Given
        val shopAnimation1 = shopAnimation()
        given(homeShopAnimationCache.get(eq(HOME_ANIMATIONS_CACHE_KEY))).willReturn(
            arrayOf(
                shopAnimation1,
            ),
        )

        // When
        val test = shopAnimationsNetworkRepository.getHomeShopAnimations("pdvId").test()

        // Then
        verify(shopAnimationApi, never()).getHomeShopAnimations(eq("pdvId"))
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValue(listOf(shopAnimation1))
    }

    @Test
    fun should_force_get_home_shopAnimations_when_has_cache() {
        // Given
        val shopAnimationsJson = shopAnimationsJson()
        val shopAnimation1 = shopAnimation()
        given(shopAnimationApi.getHomeShopAnimations(eq("pdvId"))).willReturn(
            Single.just(
                shopAnimationsJson,
            ),
        )

        // When
        val test = shopAnimationsNetworkRepository.getHomeShopAnimations("pdvId", true).test()

        // Then
        verify(shopAnimationApi).getHomeShopAnimations(eq("pdvId"))
        verify(homeShopAnimationCache).put(any(), any(), any())
        verify(homeShopAnimationCache, never()).get(any())
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValue(listOf(shopAnimation1))
    }

    @Test
    fun should_get_home_shopAnimations_from_cache_when_have_cache_and_ws_fail() {
        // Given
        given(shopAnimationApi.getHomeShopAnimations(eq("pdvId"))).willReturn(Single.error(Throwable()))
        val shopAnimation1 = shopAnimation()
        given(homeShopAnimationCache.get(eq(HOME_ANIMATIONS_CACHE_KEY))).willReturn(
            arrayOf(
                shopAnimation1,
            ),
        )

        // When
        val test = shopAnimationsNetworkRepository.getHomeShopAnimations("pdvId", true).test()

        // Then
        verify(shopAnimationApi).getHomeShopAnimations(eq("pdvId"))
        verify(homeShopAnimationCache, never()).put(any(), any(), any())
        verify(homeShopAnimationCache).get(any())
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValue(listOf(shopAnimation1))
    }

    @Test
    fun should_return_empty_list_when_ws_error_and_no_cache() {
        // Given
        given(shopAnimationApi.getHomeShopAnimations(eq("pdvId"))).willReturn(Single.error(Throwable()))
        val shopAnimation1 = shopAnimation()
        given(homeShopAnimationCache.get(eq(HOME_ANIMATIONS_CACHE_KEY))).willReturn(null)

        // When
        val test = shopAnimationsNetworkRepository.getHomeShopAnimations("pdvId", true).test()

        // Then
        verify(shopAnimationApi).getHomeShopAnimations(eq("pdvId"))
        verify(homeShopAnimationCache, never()).put(any(), any(), any())
        verify(homeShopAnimationCache).get(any())
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValue(emptyList())
    }

    @Test
    fun should_get_shop_animations_for_order_recap() {
        // Given
        val shopAnimationsJson = shopAnimationsJson()
        val shopAnimation = shopAnimation()
        given(shopAnimationApi.getOrderRecapAnimations("123")).willReturn(
            Single.just(
                shopAnimationsJson,
            ),
        )

        // When
        val test = shopAnimationsNetworkRepository.getOrderRecapAnimations("123").test()

        // Then
        verify(shopAnimationApi).getOrderRecapAnimations(eq("123"))
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValue(listOf(shopAnimation))
    }

    /* *****************************************************
     * TEST Data
     * *****************************************************/

    private fun shopAnimationJson(
        title: String = "Title",
        text: String = "Text",
        position: Int = 1,
    ) =
        ShopAnimationJson(
            title = title,
            text = text,
            footerText = "footer",
            order = position,
            images = listOf(ShopAnimationImageJson(url = "http://monimage.com", type = BACKGROUND)),
            actions = listOf(
                ShopAnimationActionsJson(
                    type = SHOP,
                    text = "text du lien",
                    value = "54",
                    typeActionUrl = JACKPOT_URL,
                ),
            ),
            type = CONTENT,
            childAnimations = null,
            id = 0,
        )

    private fun shopAnimationsJson(title: String = "Title", text: String = "Text") =
        ShopAnimationsJson(listOf(shopAnimationJson(title, text, 1)))

    private fun shopAnimation(title: String = "Title", text: String = "Text", position: Int = 1) =
        ShopAnimation(
            title = title,
            text = text,
            footerText = "footer",
            order = position,
            images = listOf(
                ShopAnimationImage(
                    url = "http://monimage.com",
                    type = ShopAnimationImageType.BACKGROUND,
                ),
            ),
            actions = listOf(
                ShopAnimationAction(
                    type = ShopAnimationActionType.SHOP,
                    text = "text du lien",
                    value = "54",
                ),
            ),
            id = 0,
        )
}
