package com.intermarche.moninter.system

import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AppVersionManagerTest {

    @Mock lateinit var repository: AppVersioningRepository

    lateinit var appVersionManager: AppVersionManager

    @Before
    fun before() {
        appVersionManager = AppVersionManager(repository = repository,
                                              applicationInfo = fullMock())
    }

    @Test
    fun should_return_not_found_status() {
        // Given
        val expected = AppVersionInfos(AppVersionInfos.Status.NOT_FOUND, "version", "url", null)
        given(repository.getVersionInfos(any())).willReturn(Single.create<AppVersionInfos> { emitter -> emitter.onSuccess(expected) })
        // Then
        appVersionManager.observeAppVersionInfo()
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertValue(expected)
    }
}