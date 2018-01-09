package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.data.network.NotFoundException
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import okhttp3.Protocol
import okhttp3.Request
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class NetworkAppVersioningRepositoryTest {
    private lateinit var api: AppVersioningApi
    private lateinit var repository: NetworkAppVersioningRepository
    private lateinit var data: Data

    @Before
    fun before() {
        api = mock()
        repository = NetworkAppVersioningRepository(api)
        data = Data()
    }

    @Test
    fun should_get_version() {
        // Given
        given(api.getInfos(any())).willReturn(Single.create<Response<VersionResponseJson>> { emitter -> emitter.onSuccess(Response.success(VersionResponseJson(data.json.optionalUpdate))) })
        // Then
        repository.getVersionInfos("version")
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(data.domain.optionalUpdate)
    }

    @Test
    fun should_throw_not_found_exception() {
        // Given
        val response = Response.error<VersionResponseJson>(mock(),
                                                           okhttp3.Response.Builder()
                                                                   .code(404)
                                                                   .message("")
                                                                   .protocol(Protocol.HTTP_1_0)
                                                                   .request(Request.Builder()
                                                                                    .url("http://ere/e")
                                                                                    .build())
                                                                   .build())
        given(api.getInfos(any())).willReturn(Single.create<Response<VersionResponseJson>> { emitter -> emitter.onSuccess(response) })
        // Then
        repository.getVersionInfos("")
                .test()
                .assertError { it is NotFoundException }
    }
}