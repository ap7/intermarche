package com.intermarche.moninter.system

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.tools.log.RemoteLogger
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AppVersionManagerTest {

    @Mock lateinit var repository: AppVersioningRepository
    @Mock lateinit var remoteLogger: RemoteLogger

    lateinit var appVersionManager: AppVersionManager

    @Before
    fun before() {
        appVersionManager = AppVersionManager(repository = repository,
                                              applicationInfo = fullMock(),
                                              remoteLogger = remoteLogger)
    }

    @Test
    fun should_log_not_found_status() {
        // Given
        val expected = AppVersionInfos(AppVersionInfos.Status.NOT_FOUND, "version", "url", null)
        given(repository.getVersionInfos(any())).willReturn(Single.create<AppVersionInfos> { emitter -> emitter.onSuccess(expected) })
        // Then
        appVersionManager.observeAppVersionInfo()
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertValue(expected)
        then(remoteLogger).should(once()).log(any())
    }

    @Test
    fun should_not_log_exception() {
        // Given
        given(repository.getVersionInfos(any())).willReturn(Single.error(Exception()))
        // Then
        appVersionManager.observeAppVersionInfo()
                .test()
                .assertNotComplete()
                .assertError(Exception::class.java)
                .assertNoValues()
        then(remoteLogger).should(never()).log(any())
    }
}