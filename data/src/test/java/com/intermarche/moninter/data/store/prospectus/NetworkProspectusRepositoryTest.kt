package com.intermarche.moninter.data.store.prospectus

import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.store.prospectus.NetworkProspectusRepository
import com.intermarche.moninter.data.network.store.prospectus.ProspectusApi
import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test

class NetworkProspectusRepositoryTest {
    private lateinit var api: ProspectusApi
    private lateinit var repository: NetworkProspectusRepository
    private lateinit var data: Data

    @Before
    fun before() {
        api = mock()
        repository = NetworkProspectusRepository(api)
        data = Data()
    }

    @Test
    fun should_get_prospectuses() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.create<ProspectusResponseJson> { emitter -> emitter.onSuccess(ProspectusResponseJson(200, "message", listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3))) })
        // Then
        repository.getProspectuses("2")
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(listOf(data.domain.prospectus1, data.domain.prospectus2, data.domain.prospectus3))
    }

    @Test
    fun should_get_error() {
        // Given
        given(api.getProspectuses(any())).willReturn(Single.create<ProspectusResponseJson> { emitter -> emitter.onSuccess(ProspectusResponseJson(300, "message", listOf())) })
        // Then
        repository.getProspectuses("2")
                .test()
                .assertError(BusinessException::class.java)
                .assertNotComplete()
                .assertNoValues()
    }
}