package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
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
    @Mock private lateinit var cache: Cache<Array<HomeProspectus>>

    private val data = Data()

    private lateinit var repository: NetworkProspectusRepository

    @Before
    fun before() {
        repository = NetworkProspectusRepository(api, cache)
    }

    @Test
    fun should_get_prospectuses() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.create<HomeProspectusResponseJson> { emitter -> emitter.onSuccess(HomeProspectusResponseJson(200, "message", listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3))) })
        // Then
        repository.getHomeProspectuses("2")
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(listOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))
        verify(cache).put(eq("2"), eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)), any())
    }

    @Test
    fun should_get_empty_prospectus() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.create<HomeProspectusResponseJson> { emitter -> emitter.onSuccess(HomeProspectusResponseJson(300, "message", listOf())) })

        // Then
        repository.getHomeProspectuses("2")
                .test()
                .assertValue(emptyList())
        verify(cache, twice()).get(any())
    }

    @Test
    fun should_get_data_from_cache_when_cache_has_prospectus() {
        // Given
        given(cache.get(eq("12345"))).willReturn(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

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

        verify(cache, never()).get(any())
        verify(cache, once()).put(eq("12345"), eq(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3)), any())
    }

    @Test
    fun should_get_data_from_cache_when_forceLoad_failed() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.error((Throwable())))
        given(cache.get(eq("12345"))).willReturn(arrayOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

        // When
        val test = repository.getHomeProspectuses("12345", forceLoad = true).test()

        // Then
        test.assertNoErrors()
                .assertComplete()
                .assertValue(listOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))

        verify(cache, once()).get(any())
        verify(api, once()).getProspectuses(any())
    }

    @Test
    fun should_get_prospectus_detail() {
        // Given
        given(api.getProspectus(17)).willReturn(Single.create<ProspectusResponseJson> { emitter -> emitter.onSuccess(ProspectusResponseJson("message", data.json.prospectusDetail)) })
        // Then
        repository.getProspectus(17)
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(data.domain.prospectusDetail)
    }
}
