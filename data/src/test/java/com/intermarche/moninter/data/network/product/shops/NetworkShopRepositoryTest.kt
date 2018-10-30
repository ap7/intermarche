package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.search.toJson
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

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
    fun should_get_homeShops_cache_when_forceLoad_failed() {
        // Given
        given(api.shopsLight("storeId")).willReturn(Single.error(Throwable()))
        given(homeShopsCache.get("storeId")).willReturn(data.json.shopsLightResponse.toHomeShops())

        // When
        val test = repository.getHomeShops("storeId", forceLoad = true).test()

        // Then
        test.assertValue(data.domain.homeShops.copy(failedToRefresh = true))
                .assertComplete()
        verify(homeShopsCache, once()).get("storeId")
    }

    @Test
    fun should_get_shop() {
        // Given
        given(api.shop("storeId", "PROMOTIONS", Query(pageSize = 999).toJson())).willReturn(Single.create<ShopJson> { emitter -> emitter.onSuccess(data.json.shopResponse) })
        // Then
        repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.shopMain)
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
        val test = repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.shopMain).test()

        // Then
        test.assertValue(data.domain.shop)
                .assertNoErrors()
                .assertComplete()
        verifyZeroInteractions(api)
    }

    @Test
    fun should_not_request_shop_cache_when_forceLoad() {
        // Given
        given(api.shop("storeId", "PROMOTIONS", Query(pageSize = 999).toJson())).willReturn(Single.create<ShopJson> { emitter -> emitter.onSuccess(data.json.shopResponse) })

        // When
        val test = repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.shopMain, forceLoad = true).test()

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
        given(api.shopProductsByCategory("storeId", "PROMOTIONS", "2875", Query(pageIndex = 1, shopCategory = Query.ShopCategory("PROMOTIONS", "2875")).toJson()))
                .willReturn(Single.just(data.json.shopProductsByCategory))

        // Then
        repository.getProductsByCategory("storeId", 0, Query(pageIndex = 1, shopCategory = Query.ShopCategory("PROMOTIONS", "2875")))
                .test()
                .assertValue(data.domain.productList)
                .assertNoErrors()
                .assertComplete()
    }

    @Ignore // TODO remove when total count and pagination will be available
    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_sizePlus1_when_first_page_and_size_equals_page_size() {
        //Given
        val previousSize = 0 //first page
        val pageSize = 2
        val pageIndex = 1
        val expectedSize = 3
        val shopProductReturn = data.json.shopProductsByCategory.copy(products = listOf(data.json.product, data.json.product))
        given(api.shopProductsByCategory("storeId", "PROMOTIONS", "2875", Query(pageIndex = pageIndex, pageSize = pageSize).toJson()))
                .willReturn(Single.create<ShopJson.CategoryJson> { emitter -> emitter.onSuccess(shopProductReturn) })

        val expected = data.domain.productList.copy(totalCount = expectedSize, lastPageIndex = pageIndex, products = listOf(data.domain.product, data.domain.product))
        //When
        val expectedValue = repository.getProductsByCategory("storeId", previousSize, Query(pageSize = pageSize, pageIndex = pageIndex, shopCategory = Query.ShopCategory("PROMOTIONS", "2875")))
                .test()

        //Then
        expectedValue.assertValue(expected)
    }

    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_size_when_first_page_and_size_superior_page_size() {
        //Given
        val previousSize = 0 //first page
        val pageSize = 2
        val pageIndex = 1
        val expectedSize = 1
        val shopProductReturn = data.json.shopProductsByCategory.copy(products = listOf(data.json.product))
        given(api.shopProductsByCategory("storeId", "PROMOTIONS", "2875", Query(pageSize = pageSize, pageIndex = pageIndex).toJson()))
                .willReturn(Single.create<ShopJson.CategoryJson> { emitter -> emitter.onSuccess(shopProductReturn) })

        val expected = data.domain.productList.copy(totalCount = expectedSize, lastPageIndex = pageIndex, products = listOf(data.domain.product))
        //When
        val expectedValue = repository.getProductsByCategory("storeId", previousSize, Query(pageSize = pageSize, pageIndex = pageIndex, shopCategory = Query.ShopCategory("PROMOTIONS", "2875")))
                .test()

        //Then
        expectedValue.assertValue(expected)
    }

    @Ignore // TODO remove when total count and pagination will be available
    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_previousSizePlusSizePlus1_when_next_page_and_size_equals_page_size() {
        //Given
        val previousSize = 3 //SecondPage of a page of 2
        val pageSize = 2
        val pageIndex = 2
        val expectedSize = 5
        val shopProductReturn = data.json.shopProductsByCategory.copy(products = listOf(data.json.product, data.json.product))
        given(api.shopProductsByCategory("storeId", "PROMOTIONS", "2875", Query(pageSize = pageSize, pageIndex = pageIndex).toJson()))
                .willReturn(Single.create<ShopJson.CategoryJson> { emitter -> emitter.onSuccess(shopProductReturn) })

        val expected = data.domain.productList.copy(totalCount = expectedSize, lastPageIndex = pageIndex, products = listOf(data.domain.product, data.domain.product))
        //When
        val expectedValue = repository.getProductsByCategory("storeId", previousSize, Query(pageSize = pageSize, pageIndex = pageIndex, shopCategory = Query.ShopCategory("PROMOTIONS", "2875")))
                .test()

        //Then
        expectedValue.assertValue(expected)
    }

    @Ignore // TODO remove when total count and pagination will be available
    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_previousSizePlusSize_when_next_page_and_size_superior_page_size() {
        //Given
        val previousSize = 3 //SecondPage of a page of 2
        val pageSize = 2
        val pageIndex = 2
        val expectedSize = 3
        val shopProductReturn = data.json.shopProductsByCategory.copy(products = listOf(data.json.product))
        given(api.shopProductsByCategory("storeId", "PROMOTIONS", "2875", Query(pageSize = pageSize, pageIndex = pageIndex).toJson()))
                .willReturn(Single.create<ShopJson.CategoryJson> { emitter -> emitter.onSuccess(shopProductReturn) })

        val expected = data.domain.productList.copy(totalCount = expectedSize, lastPageIndex = pageIndex, products = listOf(data.domain.product))
        //When
        val expectedValue = repository.getProductsByCategory("storeId", previousSize, Query(pageSize = pageSize, pageIndex = pageIndex, shopCategory = Query.ShopCategory("PROMOTIONS", "2875")))
                .test()

        //Then
        expectedValue.assertValue(expected)
    }


}
