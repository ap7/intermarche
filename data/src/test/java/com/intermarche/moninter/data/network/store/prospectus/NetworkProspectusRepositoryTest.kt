package com.intermarche.moninter.data.network.store.prospectus

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.store.prospectus.Data.Json
import com.intermarche.moninter.data.network.store.prospectus.HomeProspectusResponseJson.HomeProspectusJson
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.kapture
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.times
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.startsWith
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner
import retrofit2.Response

@RunWith(MockitoJUnitRunner.Silent::class)
class NetworkProspectusRepositoryTest {

    @Mock
    private lateinit var api: ProspectusApi

    @Mock
    private lateinit var apiItm: ProspectusITMApi

    @Mock
    private lateinit var homeProspectusCache: Cache<Array<HomeProspectus>>

    @Mock
    private lateinit var prospectusCache: Cache<Prospectus>

    @Mock
    private lateinit var prospectusListCache: Cache<ProspectusProductListResponseJson>

    @Mock
    lateinit var mockPrefs: SharedPreferences
    private val data = Data()

    private lateinit var repository: NetworkProspectusRepository

    @Before
    fun before() {

        repository = NetworkProspectusRepository(
            api,
            apiItm,
            homeProspectusCache,
            prospectusCache,
            prospectusListCache
        )
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getBonPlanId(), false)).willAnswer { true }
        FeatureFlippingLocal.init(mockPrefs)
    }

    @Test
    fun should_get_homeProspectuses() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        given(apiItm.getProspectuses(any())).willReturn(
            Single.create<List<HomeProspectusJson>> { emitter ->
                emitter.onSuccess(
                    listOf(
                        data.json.prospectus1FFOn,
                        data.json.prospectus2FFOn,
                        data.json.prospectus3FFON
                    )
                )
            }
        )
        // Then
        repository.getHomeProspectuses("2")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )
        verify(homeProspectusCache).put(
            eq("2"),
            eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)),
            any()
        )
    }

    @Test
    fun should_get_homeProspectuses_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }

        given(api.getProspectuses(any())).willReturn(
            Single.create { emitter ->
                emitter.onSuccess(
                    Response.success(
                        HomeProspectusResponseJson(
                            200,
                            "message",
                            listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3)
                        )
                    )
                )
            }
        )
        // Then
        repository.getHomeProspectuses("2")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )
        verify(homeProspectusCache).put(
            eq("2"),
            eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)),
            any()
        )
    }

    @Test
    fun should_get_empty_homeProspectus() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        given(apiItm.getProspectuses(any())).willReturn(
            Single.create { emitter ->
                emitter.onSuccess(
                    listOf()
                )
            }
        )

        // Then
        repository.getHomeProspectuses("2")
            .test()
            .assertValue(emptyList())
        verify(homeProspectusCache, once()).get(any())
    }

    @Test
    fun should_get_empty_homeProspectus_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }

        given(api.getProspectuses(any())).willReturn(
            Single.create { emitter ->
                emitter.onSuccess(
                    Response.success(HomeProspectusResponseJson(300, "message", listOf()))
                )
            }
        )

        // Then
        repository.getHomeProspectuses("2")
            .test()
            .assertValue(emptyList())
        verify(homeProspectusCache, once()).get(any())
    }

    @Test
    fun should_get_data_from_cache_when_cache_has_prospectus() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        FeatureFlippingLocal.isTesting = true
        given(homeProspectusCache.get(eq("12345"))).willReturn(
            arrayOf(
                data.domain.prospectus1,
                data.domain.prospectus2,
                data.domain.prospectus3
            )
        )

        // When
        val test = repository.getHomeProspectuses("12345").test()

        // Then
        test.assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

        verifyZeroInteractions(apiItm)
    }

    @Test
    fun should_get_data_from_cache_when_cache_has_prospectus_legacy() {
        // Given
        FeatureFlippingLocal.isTesting = true
        given(homeProspectusCache.get(eq("12345"))).willReturn(
            arrayOf(
                data.domain.prospectus1,
                data.domain.prospectus2,
                data.domain.prospectus3
            )
        )

        // When
        val test = repository.getHomeProspectuses("12345").test()

        // Then
        test.assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

        verifyZeroInteractions(api)
    }

    @Test
    fun should_not_get_data_from_cache_when_forceLoad_is_specified() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }
        FeatureFlippingLocal.isTesting = true
        given(apiItm.getProspectuses(any())).willReturn(
            Single.create<List<HomeProspectusJson>> { emitter ->
                emitter.onSuccess(
                    listOf(
                        data.json.prospectus1FFOn,
                        data.json.prospectus2FFOn,
                        data.json.prospectus3FFON
                    )
                )
            }
        )

        // When
        val test = repository.getHomeProspectuses("12345", forceLoad = true).test()

        // Then
        test.assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

        verify(homeProspectusCache, never()).get(any())
        verify(homeProspectusCache, once()).put(
            eq("12345"),
            eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)),
            any()
        )
    }

    @Test
    fun should_not_get_data_from_cache_when_forceLoad_is_specified_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }
        FeatureFlippingLocal.isTesting = true
        given(api.getProspectuses(any())).willReturn(
            Single.create { emitter ->
                emitter.onSuccess(
                    Response.success(
                        HomeProspectusResponseJson(
                            200,
                            "message",
                            listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3)
                        )
                    )
                )
            }
        )

        // When
        val test = repository.getHomeProspectuses("12345", forceLoad = true).test()

        // Then
        test.assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

        verify(homeProspectusCache, never()).get(any())
        verify(homeProspectusCache, once()).put(
            eq("12345"),
            eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)),
            any()
        )
    }

    @Test
    fun should_get_data_from_cache_when_forceLoad_failed() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }
        given(apiItm.getProspectuses(any())).willReturn(Single.error((Throwable())))
        given(homeProspectusCache.get(eq("12345"))).willReturn(
            arrayOf(
                data.domain.prospectus1,
                data.domain.prospectus2,
                data.domain.prospectus3
            )
        )

        // When
        val test = repository.getHomeProspectuses("12345", forceLoad = true).test()

        // Then
        test.assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

        verify(homeProspectusCache, once()).get(any())
        verify(apiItm, once()).getProspectuses(any())
    }

    @Test
    fun should_get_data_from_cache_when_forceLoad_failed_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }
        given(api.getProspectuses(any())).willReturn(Single.error((Throwable())))
        given(homeProspectusCache.get(eq("12345"))).willReturn(
            arrayOf(
                data.domain.prospectus1,
                data.domain.prospectus2,
                data.domain.prospectus3
            )
        )

        // When
        val test = repository.getHomeProspectuses("12345", forceLoad = true).test()

        // Then
        test.assertNoErrors()
            .assertComplete()
            .assertValue(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

        verify(homeProspectusCache, once()).get(any())
        verify(api, once()).getProspectuses(any())
    }

    @Test
    fun should_get_prospectus_detail_when_force_load_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }

        val prospectusInCache = data.domain.prospectusDetail.copy(
            listOf(
                ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                ProspectusPage(pageImageUrl = "page1.jpg", position = 1)
            )
        )
        val prospectusFromAPI = data.domain.prospectusDetail
//        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)

        given(api.getProspectus(eq(17))).willReturn(
            Single.just(
                ProspectusResponseJson(
                    "message",
                    data.json.prospectusDetail
                )
            )
        )
        // Then
        repository.getProspectus(17, true, storeId = "01309")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(prospectusFromAPI)

        verify(api, once()).getProspectus(eq(17))
        verify(prospectusCache, once()).put(eq("17"), eq(prospectusFromAPI), any())
    }

    @Test
    fun should_get_prospectus_detail_when_force_load() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        val prospectusInCache = data.domain.prospectusDetail.copy(
            listOf(
                ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                ProspectusPage(pageImageUrl = "page1.jpg", position = 1)
            )
        )
        val prospectusFromAPI = data.domain.prospectusDetail
//        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)

        given(
            apiItm.getProspectus(
                eq(17),
                eq("01309")
            )
        ).willReturn(Single.just(data.json.prospectusDetail))
        // Then
        repository.getProspectus(17, true, storeId = "01309")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(prospectusFromAPI)

        verify(apiItm, once()).getProspectus(eq(17), eq("01309"))
        verify(prospectusCache, once()).put(eq("17"), eq(prospectusFromAPI), any())
    }

    @Test
    fun should_get_prospectus_detail_when_has_cache() {
        // Given
        val prospectusInCache = data.domain.prospectusDetail.copy(
            listOf(
                ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                ProspectusPage(pageImageUrl = "page1.jpg", position = 1)
            )
        )
        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)

        // Then
        repository.getProspectus(17, storeId = "01309")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(prospectusInCache)

        verify(prospectusCache, once()).get(eq("17"))
        verifyZeroInteractions(apiItm)
    }

    @Test
    fun should_get_prospectus_detail_when_has_cache_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }

        val prospectusInCache = data.domain.prospectusDetail.copy(
            listOf(
                ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                ProspectusPage(pageImageUrl = "page1.jpg", position = 1)
            )
        )
        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)

        // Then
        repository.getProspectus(17, storeId = "01309")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(prospectusInCache)

        verify(prospectusCache, once()).get(eq("17"))
        verifyZeroInteractions(api)
    }

    @Test
    fun should_get_prospectus_detail_cache_when_api_failed_and_has_cache_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }

        val prospectusInCache = data.domain.prospectusDetail.copy(
            listOf(
                ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                ProspectusPage(pageImageUrl = "page1.jpg", position = 1)
            )
        )

        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)
        given(api.getProspectus(17)).willReturn(Single.error(RuntimeException()))

        // Then
        repository.getProspectus(17, true, storeId = "01309")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(prospectusInCache)

        verify(prospectusCache, once()).get(eq("17"))
        verify(api, once()).getProspectus(eq(17))
    }

    @Test
    fun should_get_prospectus_error_when_api_failed_and_has_no_cache() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        given(prospectusCache.get(eq("17"))).willReturn(null)
        given(apiItm.getProspectus(17, "01309")).willReturn(Single.error(RuntimeException()))

        // Then
        repository.getProspectus(17, true, storeId = "01309")
            .test()
            .assertError(RuntimeException::class.java)

        verify(prospectusCache, once()).get(eq("17"))
        verify(apiItm, once()).getProspectus(eq(17), eq("01309"))
    }

    /* *********************************************
     * Catalog invocations
     * *********************************************/

    @Test
    fun should_get_prospectus_products_from_API_when_cache_is_empty_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }
        given(prospectusListCache.get(any())).willReturn(null)
        val p1 = Data.Json().prospectusProduct1
        val response = listOf(p1).toResponse()
        given(api.getCatalog(eq(17), any(), any(), any())).willReturn(Single.just(response))

        // When
        val test =
            repository.getProspectusProductsAndFilters(17, forceLoad = false, storeId = "01309")
                .test()

        // Then
        test.assertNoErrors()
            .check(0) {
                assertThat(it.products).hasSize(1)
                assertThat(it.products[0].id).isEqualTo(p1.productId)
                assertThat(it.products[0].price).isEqualTo(12.5)
                assertThat(it.products[0].oldPrice).isEqualTo(13.5)
                assertThat(it.products[0].ean13).isEqualTo(p1.ean13)
                assertThat(it.products[0].advantage).isNotNull()
                assertThat(it.products[0].advantage).isInstanceOf(CurrentlyBenefit::class.java)
            }
        verify(prospectusListCache).put(startsWith("17"), argThat { it.products.size == 1 }, any())
    }

    @Test
    fun should_get_prospectus_products_from_API_when_cache_is_empty() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        given(prospectusListCache.get(any())).willReturn(null)
        val p1 = Data.Json().prospectusProduct1FFON
        val response = listOf(p1).toResponse()
        given(
            apiItm.getProspectusProducts(
                eq(17),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.just(response))

        // When
        val test =
            repository.getProspectusProductsAndFilters(17, forceLoad = false, storeId = "01309")
                .test()

        // Then
        test.assertNoErrors()
            .check(0) {
                assertThat(it.products).hasSize(1)
                assertThat(it.products[0].id).isEqualTo(p1.productId)
                assertThat(it.products[0].ean13).isEqualTo(p1.ean13)
                assertThat(it.products[0].price).isEqualTo(12.5)
                assertThat(it.products[0].oldPrice).isEqualTo(13.5)
                assertThat(it.products[0].advantage).isNotNull()
                assertThat(it.products[0].advantage).isInstanceOf(CurrentlyBenefit::class.java)
            }
        verify(prospectusListCache).put(startsWith("17"), argThat { it.products.size == 1 }, any())
    }

    @Test
    fun should_get_prospectus_from_cache_when_it_has_data() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        FeatureFlippingLocal.isTesting = true
        val p1 = Data.Domain().prospectusProduct1
        val products = ProspectusProducts(
            products = listOf(p1),
            filters = listOf(
                Query.Filter(
                    id = "brand-Labeyrie",
                    type = Query.Filter.Type.BRAND,
                    name = "Labeyrie",
                    productCount = null,
                    state = Query.FilterState.ENABLED,
                    lastUpdateTimeStamp = 0
                ),
                Query.Filter(
                    id = "53",
                    type = Query.Filter.Type.UNIVERSE,
                    name = "Saumon fumé",
                    productCount = null,
                    state = Query.FilterState.ENABLED,
                    lastUpdateTimeStamp = 0
                )
            )
        )
        given(prospectusListCache.get(any())).willReturn(Data.Json().prospectusProductListResponseFFOn)

        // When
        val test =
            repository.getProspectusProductsAndFilters(17, forceLoad = false, storeId = "01309")
                .test()

        // Then
        test.assertNoErrors()
            .check(0) {
                assertThat(it).isEqualTo(products)
            }
        verify(prospectusListCache, never()).put(any(), any(), any())
        verifyZeroInteractions(apiItm)
    }

    @Test
    fun should_get_prospectus_products_from_API_when_cache_is_not_empty_but_force_leagacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }

        given(FeatureFlippingConfig.isBonPlanEnabled()).willAnswer { false }
        val p1 = Json().prospectusProduct1

        val response = listOf(p1).toResponse()
        given(api.getCatalog(eq(17), any(), any(), any())).willReturn(Single.just(response))

        // When
        val test =
            repository.getProspectusProductsAndFilters(17, forceLoad = true, storeId = "01309")
                .test()

        // Then
        test.assertNoErrors()
            .check(0) {
                assertThat(it.products).hasSize(1)
                assertThat(it.products[0].id).isEqualTo(p1.productId)
                assertThat(it.products[0].ean13).isEqualTo(p1.ean13)
                assertThat(it.products[0].advantage).isNotNull()
                assertThat(it.products[0].advantage).isInstanceOf(CurrentlyBenefit::class.java)
            }

        verify(prospectusListCache).put(startsWith("17"), argThat { it.products.size == 1 }, any())
        verify(prospectusListCache, never()).get(any())
        verify(api).getCatalog(eq(17), any(), any(), any())
    }

    @Test
    fun should_get_prospectus_products_from_API_when_cache_is_not_empty_but_force() {
        // Given
        val p1 = Json().prospectusProduct1FFON
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }

        val response = listOf(p1).toResponse()
        given(
            apiItm.getProspectusProducts(
                eq(17),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.just(response))

        // When
        val test =
            repository.getProspectusProductsAndFilters(17, forceLoad = true, storeId = "01309")
                .test()

        // Then
        test.assertNoErrors()
            .check(0) {
                assertThat(it.products).hasSize(1)
                assertThat(it.products[0].id).isEqualTo(p1.productId)
                assertThat(it.products[0].ean13).isEqualTo(p1.ean13)
                assertThat(it.products[0].advantage).isNotNull()
                assertThat(it.products[0].advantage).isInstanceOf(CurrentlyBenefit::class.java)
            }

        verify(prospectusListCache).put(startsWith("17"), argThat { it.products.size == 1 }, any())
        verify(prospectusListCache, never()).get(any())
        verify(apiItm).getProspectusProducts(eq(17), eq("01309"), any(), any(), any())
    }

    @Test
    fun should_get_prospectus_products_from_API_when_cache_is_not_empty_but_force_legacy() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { false }

        val p1 = Json().prospectusProduct1
        val response = listOf(p1).toResponse()
        given(api.getCatalog(eq(17), any(), any(), any())).willReturn(Single.just(response))

        // When
        val test =
            repository.getProspectusProductsAndFilters(17, forceLoad = true, storeId = "01309")
                .test()

        // Then
        test.assertNoErrors()
            .check(0) {
                assertThat(it.products).hasSize(1)
                assertThat(it.products[0].id).isEqualTo(p1.productId)
                assertThat(it.products[0].ean13).isEqualTo(p1.ean13)
                assertThat(it.products[0].advantage).isNotNull()
                assertThat(it.products[0].advantage).isInstanceOf(CurrentlyBenefit::class.java)
            }

        verify(prospectusListCache).put(startsWith("17"), argThat { it.products.size == 1 }, any())
        verify(prospectusListCache, never()).get(any())
        verify(api).getCatalog(eq(17), any(), any(), any())
    }

    @Test
    fun should_use_different_keys_for_cache_when_queries_change() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusItmId(),
                false
            )
        ).willAnswer { true }
        given(
            apiItm.getProspectusProducts(
                any(),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.error(IllegalStateException("Test error")))

        // When
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test() // Same key
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test() // Same key
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query2",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test()
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1),
            listOf("1", "2"),
            storeId = "01309"
        ).test()
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1, 2),
            listOf("1"),
            storeId = "01309"
        ).test()
        repository.getProspectusProductsAndFilters(
            2,
            false,
            "query1",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test()

        // Then
        val keyCaptor = ArgumentCaptor.forClass(String::class.java)
        verify(prospectusListCache, times(6)).get(keyCaptor.kapture())
        assertThat(keyCaptor.allValues.distinct()).hasSize(5) // All key values for cache should be different
    }

    @Test
    fun should_use_different_keys_for_cache_when_queries_change_legacy() {
        // Given
        given(api.getCatalog(any(), any(), any(), any())).willReturn(
            Single.error(
                IllegalStateException("Test error")
            )
        )

        // When
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test() // Same key
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test() // Same key
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query2",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test()
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1),
            listOf("1", "2"),
            storeId = "01309"
        ).test()
        repository.getProspectusProductsAndFilters(
            1,
            false,
            "query1",
            listOf(1, 2),
            listOf("1"),
            storeId = "01309"
        ).test()
        repository.getProspectusProductsAndFilters(
            2,
            false,
            "query1",
            listOf(1, 2),
            listOf("1", "2"),
            storeId = "01309"
        ).test()

        // Then
        val keyCaptor = ArgumentCaptor.forClass(String::class.java)
        verify(prospectusListCache, times(6)).get(keyCaptor.kapture())
        assertThat(keyCaptor.allValues.distinct()).hasSize(5) // All key values for cache should be different
    }
}

private fun List<ProspectusProductJson>.toResponse(): ProspectusProductListResponseJson =
    ProspectusProductListResponseJson(
        products = this,
        marks = this.mapNotNull { it.brand }.distinct(),
        universes = this.map {
            ProspectusUniverseJson(it.universeId, it.universe ?: "")
        }.distinct()
    )
