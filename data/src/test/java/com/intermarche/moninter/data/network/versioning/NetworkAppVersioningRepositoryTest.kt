package com.intermarche.moninter.data.network.versioning

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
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

    private val testDispatcher = StandardTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Test
    @Ignore
    fun should_get_version() {
        runTest {
            // Given
            given(
                api.getInfos(any()),
            ).willReturn(VersionResponseJson(data.json.optionalUpdate))

            // Then
            Truth.assertThat(repository.getVersionInfos("version").getOrNull())
                .isEqualTo(data.domain.optionalUpdate)
        }
    }
}
