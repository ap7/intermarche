package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test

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
        given(api.getInfos(any())).willReturn(
            Single.create<VersionResponseJson> { emitter ->
                emitter.onSuccess(
                    VersionResponseJson(data.json.optionalUpdate)
                )
            }
        )
        // Then
        repository.getVersionInfos("version")
            .test()
            .assertNoErrors()
            .assertComplete()
            .assertValue(data.domain.optionalUpdate)
    }
}
