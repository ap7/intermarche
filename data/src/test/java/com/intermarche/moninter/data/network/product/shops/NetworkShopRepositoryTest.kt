package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.search.toJson
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkShopRepositoryTest {
    private val data = Data()
    private lateinit var repository: NetworkShopRepository

    @Mock
    private lateinit var api: ProductSearchApi

    @Mock
    private lateinit var homeShopsCache: Cache<HomeShops>

    @Mock
    private lateinit var shopCache: Cache<Shop>

    @Mock
    private lateinit var galleryCache: Cache<Gallery>

    @Mock
    private lateinit var scoreLevelsRepository: ScoreLevelsRepository

    @Before
    fun before() {
        FeatureFlippingLocal.init(mock())
        repository = NetworkShopRepository(
            api,
            homeShopsCache,
            shopCache,
            galleryCache,
            scoreLevelsRepository,
        )
        given(scoreLevelsRepository.getScoreLevels()).willReturn(Single.just(emptyList()))
    }

    @Test
    fun should_get_home_shops() {
        // Given
        given(api.shopsLight("storeId")).willReturn(
            Single.create<ShopsLightJson> { emitter ->
                emitter.onSuccess(
                    data.json.shopsLightResponse,
                )
            },
        )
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

        verifyNoInteractions(api)
    }

    @Test
    fun should_not_get_result_from_cache_when_forceLoad_is_set() {
        // Given
        given(api.shopsLight("storeId")).willReturn(
            Single.create<ShopsLightJson> { emitter ->
                emitter.onSuccess(
                    data.json.shopsLightResponse,
                )
            },
        )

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
        given(
            api.shop(
                "storeId",
                "PROMOTIONS",
                Query().toJson(),
            ),
        ).willReturn(
            Single.create<ShopJson> { emitter -> emitter.onSuccess(data.json.shopResponse) },
        )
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
        val test =
            repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.shopMain)
                .test()

        // Then
        test.assertValue(data.domain.shop)
            .assertNoErrors()
            .assertComplete()
        verifyNoInteractions(api)
    }

    @Test
    fun should_not_request_shop_cache_when_forceLoad() {
        // Given
        given(
            api.shop(
                "storeId",
                "PROMOTIONS",
                Query().toJson(),
            ),
        ).willReturn(
            Single.create<ShopJson> { emitter -> emitter.onSuccess(data.json.shopResponse) },
        )

        // When
        val test = repository.getShop(
            "storeId",
            "PROMOTIONS",
            data.json.benefits.imageUrls?.shopMain,
            forceLoad = true,
        ).test()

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
        given(
            api.shopProductsByCategory(
                "storeId",
                "14421",
                "2875",
                Query(
                    pageIndex = 1,
                    shopCategory = Query.ShopCategory("PROMOTIONS", "2875"),
                ).toJson(),
            ),
        )
            .willReturn(Single.just(data.json.shopProductsByCategory))

        // Then
        repository.getProductByQuery(
            "storeId",
            Query(pageIndex = 1, shopCategory = Query.ShopCategory("14421", "2875")),
        )
            .test()
            .assertValue(data.domain.productList)
            .assertNoErrors()
            .assertComplete()
    }

    // ================================================
    // A partir de là uniquement des test sur le hack de pagination
    // ================================================

    @Ignore // TODO remove when total count and pagination will be available
    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_sizePlus1_when_first_page_and_size_equals_page_size() {
        // Given
        val pageSize = 2
        val pageIndex = 1
        val expectedSize = 3
        val shopProductReturn = data.json.shopProductsByCategory.copy(
            products = listOf(
                data.json.product,
                data.json.product,
            ),
        )
        given(
            api.shopProductsByCategory(
                "storeId",
                "PROMOTIONS",
                "2875",
                Query(pageIndex = pageIndex, pageSize = pageSize).toJson(),
            ),
        )
            .willReturn(
                Single.create<ShopJson.CategoryJson> { emitter ->
                    emitter.onSuccess(
                        shopProductReturn,
                    )
                },
            )

        val expected = data.domain.productList.copy(
            totalCount = expectedSize,
            lastPageIndex = pageIndex,
            products = listOf(data.domain.product, data.domain.product),
        )
        // When
        val expectedValue = repository.getProductByQuery(
            "storeId",
            Query(
                pageSize = pageSize,
                pageIndex = pageIndex,
                shopCategory = Query.ShopCategory("PROMOTIONS", "2875"),
            ),
        )
            .test()

        // Then
        expectedValue.assertValue(expected)
    }

    @Ignore
    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_size_when_first_page_and_size_superior_page_size() {
        // Given
        val pageSize = 2
        val pageIndex = 1
        val expectedSize = 1
        val shopProductReturn =
            data.json.shopProductsByCategory.copy(products = listOf(data.json.product))
        given(
            api.shopProductsByCategory(
                "storeId",
                "PROMOTIONS",
                "2875",
                Query(pageSize = pageSize, pageIndex = pageIndex).toJson(),
            ),
        )
            .willReturn(
                Single.create<ShopJson.CategoryJson> { emitter ->
                    emitter.onSuccess(
                        shopProductReturn,
                    )
                },
            )

        val expected = data.domain.productList.copy(
            totalCount = expectedSize,
            lastPageIndex = pageIndex,
            products = listOf(data.domain.product),
        )
        // When
        val expectedValue = repository.getProductByQuery(
            "storeId",
            Query(
                pageSize = pageSize,
                pageIndex = pageIndex,
                shopCategory = Query.ShopCategory("PROMOTIONS", "2875"),
            ),
        )
            .test()

        // Then
        expectedValue.assertValue(expected)
    }

    @Ignore
    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_previousSizePlusSizePlus1_when_next_page_and_size_equals_page_size() {
        // Given
        val pageSize = 2
        val pageIndex = 2
        val expectedSize = 5
        val shopProductReturn = data.json.shopProductsByCategory.copy(
            products = listOf(
                data.json.product,
                data.json.product,
            ),
        )
        given(
            api.shopProductsByCategory(
                "storeId",
                "PROMOTIONS",
                "2875",
                Query(pageSize = pageSize, pageIndex = pageIndex).toJson(),
            ),
        )
            .willReturn(
                Single.create<ShopJson.CategoryJson> { emitter ->
                    emitter.onSuccess(
                        shopProductReturn,
                    )
                },
            )

        val expected = data.domain.productList.copy(
            totalCount = expectedSize,
            lastPageIndex = pageIndex,
            products = listOf(data.domain.product, data.domain.product),
        )
        // When
        val expectedValue = repository.getProductByQuery(
            "storeId",
            Query(
                pageSize = pageSize,
                pageIndex = pageIndex,
                shopCategory = Query.ShopCategory("PROMOTIONS", "2875"),
            ),
        )
            .test()

        // Then
        expectedValue.assertValue(expected)
    }

    @Ignore
    @Test
    fun should_get_products_by_category_with_totalCountProduct_equals_previousSizePlusSize_when_next_page_and_size_superior_page_size() {
        // Given
        val pageSize = 2
        val pageIndex = 2
        val expectedSize = 3
        val shopProductReturn =
            data.json.shopProductsByCategory.copy(products = listOf(data.json.product))
        given(
            api.shopProductsByCategory(
                "storeId",
                "PROMOTIONS",
                "2875",
                Query(pageSize = pageSize, pageIndex = pageIndex).toJson(),
            ),
        )
            .willReturn(
                Single.create<ShopJson.CategoryJson> { emitter ->
                    emitter.onSuccess(
                        shopProductReturn,
                    )
                },
            )

        val expected = data.domain.productList.copy(
            totalCount = expectedSize,
            lastPageIndex = pageIndex,
            products = listOf(data.domain.product),
        )
        // When
        val expectedValue = repository.getProductByQuery(
            "storeId",
            Query(
                pageSize = pageSize,
                pageIndex = pageIndex,
                shopCategory = Query.ShopCategory("PROMOTIONS", "2875"),
            ),
        )
            .test()

        // Then
        expectedValue.assertValue(expected)
    }

    /* *****************************************************
     * Gallery
     * *****************************************************/
    @Test
    fun should_get_galleries_from_cache_when_force_false_and_have_cache() {
        // Given
        val gallery = data.domain.gallery
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(gallery)

        // When
        val test = repository.getShopGallery("storeId", "PROMOTIONS", false).test()

        // Then
        test.assertNoErrors().assertValueAt(0) {
            it == gallery
        }
        verify(api, never()).shopGallery(any(), any())
    }

    @Test
    fun should_get_galleries_from_cache_when_true_ws_failed() {
        // Given
        val gallery = data.domain.gallery
        given(galleryCache.get(eq("storeId" + "PROMOTIONS"))).willReturn(gallery)
        given(
            api.shopGallery(
                eq("storeId"),
                eq("PROMOTIONS"),
            ),
        ).willReturn(Single.error(Throwable()))

        // When
        val test = repository.getShopGallery("storeId", "PROMOTIONS", true).test()

        // Then
        test.assertNoErrors().assertValueAt(0) {
            it == gallery
        }
        verify(api, once()).shopGallery(any(), any())
        verify(galleryCache, once()).get(eq("storeIdPROMOTIONS"))
    }

    @Test
    fun should_throwable_when_ws_failed_and_no_cache() {
        // Given
        val gallery = data.domain.gallery
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(null)
        given(
            api.shopGallery(
                eq("storeId"),
                eq("PROMOTIONS"),
            ),
        ).willReturn(Single.error(Throwable()))

        // When
        val test = repository.getShopGallery("storeId", "PROMOTIONS", true).test()

        // Then
        test.assertError {
            it is Throwable
        }
        verify(api, once()).shopGallery(any(), any())
        verify(galleryCache, once()).get(eq("storeIdPROMOTIONS"))
    }

    /* *****************************************************
     * getGalleries
     * *****************************************************/

    @Test
    fun should_get_galleries_from_ws_when_force_true() {
        // Given
        val galleries = data.domain.galleries
        val homeGallery = data.domain.gallery
        given(api.shopGalleries(eq("storeId"))).willReturn(Single.just(data.json.galleries))

        // When
        val test = repository.getShopGalleries("storeId", true).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
        verify(galleryCache, once()).put(
            eq("storeIdPROMOTIONS"),
            eq(galleries.promoGallery!!),
            any(),
        )
        verify(galleryCache, once()).put(eq("storeIdHOME"), eq(homeGallery), any())
    }

    @Test
    fun should_get_galleries_from_cache_when_force_false_and_both_gallery_are_set() {
        // Given
        val galleries = data.domain.galleries
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(data.domain.promoGallery)
        given(galleryCache.get(eq("storeIdHOME"))).willReturn(data.domain.gallery)

        // When
        val test = repository.getShopGalleries("storeId", false).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
    }

    @Test
    fun should_get_galleries_from_ws_when_force_false_and_cachePROMO_null() {
        // Given
        val galleries = data.domain.galleries
        val homeGallery = data.domain.gallery
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(null)
        given(galleryCache.get(eq("storeIdHOME"))).willReturn(data.domain.gallery)
        given(api.shopGalleries(eq("storeId"))).willReturn(Single.just(data.json.galleries))

        // When
        val test = repository.getShopGalleries("storeId", false).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
        verify(galleryCache, once()).put(
            eq("storeIdPROMOTIONS"),
            eq(galleries.promoGallery!!),
            any(),
        )
        verify(galleryCache, once()).put(eq("storeIdHOME"), eq(homeGallery), any())
    }

    @Test
    fun should_get_galleries_from_ws_when_force_false_and_cacheHOME_null() {
        // Given
        val galleries = data.domain.galleries
        val homeGallery = data.domain.gallery
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(data.domain.promoGallery)
        given(galleryCache.get(eq("storeIdHOME"))).willReturn(null)
        given(api.shopGalleries(eq("storeId"))).willReturn(Single.just(data.json.galleries))

        // When
        val test = repository.getShopGalleries("storeId", false).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
        verify(galleryCache, once()).put(
            eq("storeIdPROMOTIONS"),
            eq(galleries.promoGallery!!),
            any(),
        )
        verify(galleryCache, once()).put(eq("storeIdHOME"), eq(homeGallery), any())
    }

    @Test
    fun should_get_galleries_from_cache_when_Ws_Erreur_and_force_true_and_both_cache_not_null() {
        // Given
        val galleries = data.domain.galleries
        val homeGallery = data.domain.gallery
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(data.domain.promoGallery)
        given(galleryCache.get(eq("storeIdHOME"))).willReturn(data.domain.gallery)
        given(api.shopGalleries(eq("storeId"))).willReturn(Single.error(Throwable()))

        // When
        val test = repository.getShopGalleries("storeId", true).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
        verify(galleryCache, once()).get(eq("storeIdPROMOTIONS"))
        verify(galleryCache, once()).get(eq("storeIdHOME"))
        verify(api, once()).shopGalleries(any())
    }

    @Test
    fun should_get_galleries_from_cache_when_Ws_Erreur_and_force_true_and_home_cache_null() {
        // Given
        val galleries = HomeGalleries(promoGallery = data.domain.promoGallery, homeGallery = null)
        val homeGallery = data.domain.gallery
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(data.domain.promoGallery)
        given(galleryCache.get(eq("storeIdHOME"))).willReturn(null)
        given(api.shopGalleries(eq("storeId"))).willReturn(Single.error(Throwable()))

        // When
        val test = repository.getShopGalleries("storeId", true).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
        verify(galleryCache, once()).get(eq("storeIdPROMOTIONS"))
        verify(galleryCache, once()).get(eq("storeIdHOME"))
        verify(api, once()).shopGalleries(any())
    }

    @Test
    fun should_get_galleries_from_cache_when_Ws_Erreur_and_force_true_and_promo_cache_null() {
        // Given
        val galleries = HomeGalleries(promoGallery = null, homeGallery = data.domain.gallery)
        val homeGallery = data.domain.gallery
        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(null)
        given(galleryCache.get(eq("storeIdHOME"))).willReturn(data.domain.gallery)
        given(api.shopGalleries(eq("storeId"))).willReturn(Single.error(Throwable()))

        // When
        val test = repository.getShopGalleries("storeId", true).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
        verify(galleryCache, once()).get(eq("storeIdPROMOTIONS"))
        verify(galleryCache, once()).get(eq("storeIdHOME"))
        verify(api, once()).shopGalleries(any())
    }

    @Test
    fun should_get_galleries_from_cache_when_Ws_Erreur_and_force_true_and_both_cache_null() {
        // Given

        given(galleryCache.get(eq("storeIdPROMOTIONS"))).willReturn(null)
        given(galleryCache.get(eq("storeIdHOME"))).willReturn(null)
        given(api.shopGalleries(eq("storeId"))).willReturn(Single.error(Throwable()))

        // When
        val test = repository.getShopGalleries("storeId", true).test()

        // Then
        test.assertError {
            it is Throwable
        }
        verify(galleryCache, once()).get(eq("storeIdPROMOTIONS"))
        verify(galleryCache, once()).get(eq("storeIdHOME"))
        verify(api, once()).shopGalleries(any())
    }

    @Test
    fun should_update_cache_when_ws_return_empty_result() {
        // Given
        val jsonGalleries = ShopGaleriesJson(emptyList())
        val galleries = HomeGalleries(promoGallery = null, homeGallery = null)

        given(api.shopGalleries(eq("storeId"))).willReturn(Single.just(jsonGalleries))

        // When
        val test = repository.getShopGalleries("storeId", true).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it == galleries
            }
        verify(galleryCache, once()).drop(eq("storeIdPROMOTIONS"))
        verify(galleryCache, once()).drop(eq("storeIdHOME"))
        verify(api, once()).shopGalleries(any())
    }
}
