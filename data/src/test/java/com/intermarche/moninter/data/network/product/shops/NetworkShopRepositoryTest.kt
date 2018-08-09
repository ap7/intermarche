package com.intermarche.moninter.data.network.product.shops

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class NetworkShopRepositoryTest {
    private val data = Data()
    private lateinit var repository: NetworkShopRepository

    @Mock private lateinit var api: ProductSearchApi
    @Mock private lateinit var homeShopsCache: Cache<HomeShops>
    @Mock private lateinit var shopCache: Cache<Shop>

    @Before
    fun before() {
        repository = NetworkShopRepository(api, homeShopsCache, shopCache)
    }

    @Test
    fun should_get_home_shops() {
        // Given
        given(api.shopsLight("storeId")).willReturn(Single.create<ShopsLightJson> { emitter -> emitter.onSuccess(data.json.shopsLightResponse) })
        // Then
        repository.getHomeShops("storeId")
                .test()
                .assertValue(data.domain.homeShops)
                .assertNoErrors()
                .assertComplete()
        verify(homeShopsCache).put(eq("storeId"), eq(data.domain.homeShops), any())
    }

    @Test
    fun should_get_homeShops_from_cache_when_cache_is_present() {
        // Given
        given(homeShopsCache.get("storeId")).willReturn(data.json.shopsLightResponse.toHomeShops())

        // When
        val test = repository.getHomeShops("storeId")
                .test()

        // Then
        test.assertValue(data.domain.homeShops)
                .assertNoErrors()
                .assertComplete()

        verifyZeroInteractions(api)
    }

    @Test
    fun should_not_get_result_from_cache_when_forceLoad_is_set() {
        // Given
        given(api.shopsLight("storeId")).willReturn(Single.create<ShopsLightJson> { emitter -> emitter.onSuccess(data.json.shopsLightResponse) })

        // When
        val test = repository.getHomeShops("storeId", forceLoad = true).test()

        // Then
        test
                .assertValue(data.domain.homeShops)
                .assertNoErrors()
                .assertComplete()
        verify(homeShopsCache).put(eq("storeId"), eq(data.domain.homeShops), any())
        verify(homeShopsCache, never()).get(any())
    }


    @Test
    fun should_get_shop() {
        // Given
        given(api.shop("storeId", "PROMOTIONS")).willReturn(Single.create<ShopJson> { emitter -> emitter.onSuccess(data.json.shopResponse) })
        // Then
        repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.get(0))
                .test()
                .assertValue(data.domain.shop)
                .assertNoErrors()
                .assertComplete()
        verify(shopCache).put(eq("storeId:PROMOTIONS"), eq(data.domain.shop), any())
    }

    @Test
    fun should_get_shop_from_cache_when_it_is_present() {
        // Given
        given(shopCache.get("storeId:PROMOTIONS")).willReturn(data.domain.shop)

        // When
        val test = repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.get(0)).test()

        // Then
        test.assertValue(data.domain.shop)
                .assertNoErrors()
                .assertComplete()
        verifyZeroInteractions(api)
    }

    @Test
    fun should_not_request_shop_cache_when_forceLoad() {
        // Given
        given(api.shop("storeId", "PROMOTIONS")).willReturn(Single.create<ShopJson> { emitter -> emitter.onSuccess(data.json.shopResponse) })

        // When
        val test = repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.get(0), forceLoad = true).test()

        // Then
        test.assertValue(data.domain.shop)
                .assertNoErrors()
                .assertComplete()
        verify(shopCache).put(eq("storeId:PROMOTIONS"), eq(data.domain.shop), any())
        verify(shopCache, never()).get(any())
    }

    @Test
    fun should_get_products_by_category() {
        // Given
        given(api.shopProductsByCategory("storeId", "PROMOTIONS", "2875", 0, 20))
                .willReturn(Single.create<ShopJson.CategoryJson> { emitter -> emitter.onSuccess(data.json.shopProductsByCategory) })
        // Then
        repository.getProductsByCategory("storeId", Query(shopCategory = Query.ShopCategory("PROMOTIONS", "2875")))
                .test()
                .assertValue(data.domain.productList)
                .assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_get_tomorrow_at_midnight() {
        // Given

        // When
        val instant = repository.untilTomorrow()

        // Then
        val tomorrow = ZonedDateTime.ofInstant(instant, ZONE_ID_PARIS)
        assertThat(tomorrow.toLocalDate().minusDays(1)).isEqualTo(LocalDate.now())
        assertThat(tomorrow.toLocalTime()).isEqualTo(LocalTime.of(0, 0, 0, 0))

    }

}
