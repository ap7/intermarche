package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkProspectusRepositoryTest {

    @Mock private lateinit var api: ProspectusApi
    @Mock private lateinit var homeProspectusCache: Cache<Array<HomeProspectus>>
    @Mock private lateinit var prospectusCache: Cache<Prospectus>
    private val data = Data()

    private lateinit var repository: NetworkProspectusRepository

    @Before
    fun before() {

        repository = NetworkProspectusRepository(api, homeProspectusCache, prospectusCache)
    }

    @Test
    fun should_get_homeProspectuses() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.create<HomeProspectusResponseJson> { emitter -> emitter.onSuccess(HomeProspectusResponseJson(200, "message", listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3))) })
        // Then
        repository.getHomeProspectuses("2")
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(listOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))
        verify(homeProspectusCache).put(eq("2"), eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)), any())
    }

    @Test
    fun should_get_empty_homeProspectus() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.create<HomeProspectusResponseJson> { emitter -> emitter.onSuccess(HomeProspectusResponseJson(300, "message", listOf())) })

        // Then
        repository.getHomeProspectuses("2")
                .test()
                .assertValue(emptyList())
        verify(homeProspectusCache, twice()).get(any())
    }

    @Test
    fun should_get_data_from_cache_when_cache_has_prospectus() {
        // Given
        given(homeProspectusCache.get(eq("12345"))).willReturn(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

        // When
        val test = repository.getHomeProspectuses("12345").test()

        // Then
        test.assertNoErrors()
                .assertComplete()
                .assertValue(listOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

        verifyZeroInteractions(api)
    }

    @Test
    fun should_not_get_data_from_cache_when_forceLoad_is_specified() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.create<HomeProspectusResponseJson> { emitter -> emitter.onSuccess(HomeProspectusResponseJson(200, "message", listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3))) })

        // When
        val test = repository.getHomeProspectuses("12345", forceLoad = true).test()

        // Then
        test.assertNoErrors()
                .assertComplete()
                .assertValue(listOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

        verify(homeProspectusCache, never()).get(any())
        verify(homeProspectusCache, once()).put(eq("12345"), eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)), any())
    }

    @Test
    fun should_get_data_from_cache_when_forceLoad_failed() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.error((Throwable())))
        given(homeProspectusCache.get(eq("12345"))).willReturn(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

        // When
        val test = repository.getHomeProspectuses("12345", forceLoad = true).test()

        // Then
        test.assertNoErrors()
                .assertComplete()
                .assertValue(listOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

        verify(homeProspectusCache, once()).get(any())
        verify(api, once()).getProspectuses(any())
    }

    @Test
    fun should_get_prospectus_detail_when_force_load() {
        // Given
        val prospectusInCache = data.domain.prospectusDetail.copy(listOf(ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                                                                         ProspectusPage(pageImageUrl = "page1.jpg", position = 1)))
        val prospectusFromAPI = data.domain.prospectusDetail
//        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)

        given(api.getProspectus(eq(17))).willReturn(Single.just(ProspectusResponseJson("message", data.json.prospectusDetail)))
        // Then
        repository.getProspectus(17, true)
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(prospectusFromAPI)

        verify(api, once()).getProspectus(eq(17))
        verify(prospectusCache, once()).put(eq("17"), eq(prospectusFromAPI), any())
    }

    @Test
    fun should_get_prospectus_detail_when_has_cache() {
        // Given
        val prospectusInCache = data.domain.prospectusDetail.copy(listOf(ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                                                                         ProspectusPage(pageImageUrl = "page1.jpg", position = 1)))
        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)

        // Then
        repository.getProspectus(17)
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(prospectusInCache)

        verify(prospectusCache, once()).get(eq("17"))
        verifyZeroInteractions(api)
    }

    @Test
    fun should_get_prospectus_detail_cache_when_api_failed_and_has_cache() {
        // Given
        val prospectusInCache = data.domain.prospectusDetail.copy(listOf(ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                                                                         ProspectusPage(pageImageUrl = "page1.jpg", position = 1)))

        given(prospectusCache.get(eq("17"))).willReturn(prospectusInCache)
        given(api.getProspectus(17)).willReturn(Single.error(RuntimeException()))

        // Then
        repository.getProspectus(17, true)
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
        given(prospectusCache.get(eq("17"))).willReturn(null)
        given(api.getProspectus(17)).willReturn(Single.error(RuntimeException()))

        // Then
        repository.getProspectus(17, true)
                .test()
                .assertError(RuntimeException::class.java)

        verify(prospectusCache, once()).get(eq("17"))
        verify(api, once()).getProspectus(eq(17))
    }
}
