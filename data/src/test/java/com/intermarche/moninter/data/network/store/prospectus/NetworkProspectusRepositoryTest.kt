package com.intermarche.moninter.data.network.store.prospectus

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.store.prospectus.Data.Json
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.BuildConfig
import com.intermarche.moninter.utils.CoroutinesTestRule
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.startsWith
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class NetworkProspectusRepositoryTest {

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

    @OptIn(ExperimentalCoroutinesApi::class)
    val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    private lateinit var repository: NetworkProspectusRepository

    @Before
    fun before() {

        repository = NetworkProspectusRepository(
            apiItm,
            homeProspectusCache,
            prospectusCache,
            prospectusListCache
        )
        FeatureFlippingLocal.init(mockPrefs)

        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getProspectusIpaperId(),
                if (BuildConfig.FLAVOR == "fr") false else true
            )
        ).willReturn(false)
    }

    @Test
    fun should_choose_regular_api_FF_ipaper_OFF() {
        runTest {
            given(
                mockPrefs.getBoolean(
                    eq(FeatureFlippingConfig.getProspectusIpaperId()),
                    any()
                )
            ).willReturn(false)
            given(apiItm.getProspectusesIpaper("2")).willReturn(ProspectusIpaperListJson())
            given(apiItm.getProspectuses("2")).willReturn(listOf())
            repository.getHomeProspectuses("2")
            verify(apiItm, once()).getProspectuses(eq("2"))
            verify(apiItm, never()).getProspectusesIpaper(eq("2"))
        }
    }

    @Test
    fun should_choose_ipaper_api_FF_ON() {
        runTest {
            given(
                mockPrefs.getBoolean(
                    eq(FeatureFlippingConfig.getProspectusIpaperId()),
                    any()
                )
            ).willReturn(true)
            given(apiItm.getProspectusesIpaper("2")).willReturn(ProspectusIpaperListJson())
            given(apiItm.getProspectuses("2")).willReturn(listOf())
            repository.getHomeProspectuses("2")
            verify(apiItm, never()).getProspectuses(eq("2"))
            verify(apiItm, once()).getProspectusesIpaper(eq("2"))
        }
    }

    @Test
    fun should_get_homeProspectuses() {
        runTest {
            given(
                mockPrefs.getBoolean(
                    eq(FeatureFlippingConfig.getProspectusIpaperId()),
                    any()
                )
            ).willReturn(false)
            // Given
            given(apiItm.getProspectuses("2")).willReturn(
                listOf(
                    data.json.prospectus1,
                    data.json.prospectus2,
                    data.json.prospectus3
                )
            )
            // Then
            Truth.assertThat(repository.getHomeProspectuses("2"))
                .isEqualTo(
                    Result.success(
                        listOf(
                            data.domain.prospectus1,
                            data.domain.prospectus2,
                            data.domain.prospectus3
                        )
                    )
                )
            verify(homeProspectusCache).put(
                eq("2"),
                eq(
                    arrayOf(
                        data.domain.prospectus1,
                        data.domain.prospectus2,
                        data.domain.prospectus3
                    )
                ),
                any()
            )
        }
    }

    @Test
    fun should_get_empty_homeProspectus() {
        runTest {
            given(
                mockPrefs.getBoolean(
                    FeatureFlippingConfig.getProspectusIpaperId(),
                    FeatureFlippingConfig.isProspectusIpaperEnabled()
                )
            ).willReturn(false)
            given(apiItm.getProspectuses(any())).willReturn(
                listOf()
            )

            // Then
            Truth.assertThat(repository.getHomeProspectuses("2"))
                .isEqualTo(Result.success(listOf<HomeProspectus>()))
            verify(homeProspectusCache, once()).get(any())
        }
    }

    @Test
    fun should_get_data_from_cache_when_cache_has_prospectus() {
        runTest {
            // Given
            FeatureFlippingLocal.isTesting = true
            given(
                mockPrefs.getBoolean(
                    FeatureFlippingConfig.getProspectusIpaperId(),
                    FeatureFlippingConfig.isProspectusIpaperEnabled()
                )
            ).willReturn(false)
            given(homeProspectusCache.get(eq("12345"))).willReturn(
                arrayOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

            // When
            val test = repository.getHomeProspectuses("12345").getOrNull()

            // Then
            Truth.assertThat(test).isEqualTo(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

            verifyNoInteractions(apiItm)
        }
    }

    @Test
    fun should_not_get_data_from_cache_when_forceLoad_is_specified() {
        runTest {
            given(
                mockPrefs.getBoolean(
                    FeatureFlippingConfig.getProspectusIpaperId(),
                    FeatureFlippingConfig.isProspectusIpaperEnabled()
                )
            ).willReturn(false)
            // Given
            FeatureFlippingLocal.isTesting = true
            given(apiItm.getProspectuses(any())).willReturn(
                listOf(
                    data.json.prospectus1,
                    data.json.prospectus2,
                    data.json.prospectus3
                )
            )

            // When
            val test = repository.getHomeProspectuses("12345", forceLoad = true).getOrNull()
            Truth.assertThat(test).isEqualTo(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

            verify(homeProspectusCache, never()).get(any())
            verify(homeProspectusCache, once()).put(
                eq("12345"),
                eq(
                    arrayOf(
                        data.domain.prospectus1,
                        data.domain.prospectus2,
                        data.domain.prospectus3
                    )
                ),
                any()
            )
        }
    }

    @Test
    fun should_get_data_from_cache_when_forceLoad_failed() {
        runTest {
            given(
                mockPrefs.getBoolean(
                    eq(FeatureFlippingConfig.getProspectusIpaperId()),
                    any()
                )
            ).willReturn(false)
            // Given
            given(apiItm.getProspectuses(any())).willThrow(RuntimeException())
            given(homeProspectusCache.get(eq("12345"))).willReturn(
                arrayOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

            // When
            val test = repository.getHomeProspectuses("12345", forceLoad = true).getOrNull()
            Truth.assertThat(test).isEqualTo(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

            verify(homeProspectusCache, once()).get(any())
            verify(apiItm, once()).getProspectuses(any())
        }
    }

    @Test
    fun should_get_data_from_cache_when_forceLoad_failed_ipper() {
        runTest {
            given(
                mockPrefs.getBoolean(
                    eq(FeatureFlippingConfig.getProspectusIpaperId()),
                    any()
                )
            ).willReturn(true)
            // Given
            given(apiItm.getProspectusesIpaper(any())).willThrow(RuntimeException())
            given(homeProspectusCache.get(eq("12345"))).willReturn(
                arrayOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

            // When
            val test = repository.getHomeProspectuses("12345", forceLoad = true).getOrNull()
            Truth.assertThat(test).isEqualTo(
                listOf(
                    data.domain.prospectus1,
                    data.domain.prospectus2,
                    data.domain.prospectus3
                )
            )

            verify(homeProspectusCache, once()).get(any())
            verify(apiItm, once()).getProspectusesIpaper(eq("12345"))
        }
    }

    @Test
    fun should_get_prospectus_detail_when_force_load() {
        // Given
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
        verifyNoInteractions(apiItm)
    }

    @Test
    fun should_get_prospectus_error_when_api_failed_and_has_no_cache() {
        // Given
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
    fun should_get_prospectus_products_from_API_when_cache_is_empty() {
        // Given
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

        FeatureFlippingLocal.isTesting = true
        val p1 = Data.Domain().prospectusProduct1
        val products = ProspectusProducts(
            products = listOf(p1),
            filters = listOf(
                Query.Filter(
                    id = "brand-Labeyrie",
                    type = FilterType.BRAND,
                    name = "Labeyrie",
                    productCount = null,
                    state = Query.FilterState.ENABLED,
                    lastUpdateTimeStamp = 0
                ),
                Query.Filter(
                    id = "53",
                    type = FilterType.UNIVERSE,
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
        verifyNoInteractions(apiItm)
    }

    @Test
    fun should_get_prospectus_products_from_API_when_cache_is_not_empty_but_force() {
        // Given
        val p1 = Json().prospectusProduct1FFON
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
    fun should_use_different_keys_for_cache_when_queries_change() {
        // Given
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
}

private fun List<ProspectusProductJson>.toResponse(): ProspectusProductListResponseJson =
    ProspectusProductListResponseJson(
        products = this,
        marks = this.mapNotNull { it.brand }.distinct(),
        universes = this.map {
            ProspectusUniverseJson(it.universeId, it.universe ?: "")
        }.distinct()
    )
