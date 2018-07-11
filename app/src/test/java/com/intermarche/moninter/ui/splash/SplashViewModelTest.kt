package com.intermarche.moninter.ui.splash

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.tools.log.RemoteLogger
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SplashViewModelTest {

    lateinit var viewModel: SplashViewModel
    @Mock lateinit var repository: AppVersioningRepository
    @Mock lateinit var userSession: UserSession
    @Mock lateinit var remoteLogger: RemoteLogger
    @Mock lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Before
    fun before() {
        viewModel = SplashViewModel(repository, userLocalStoreRepository, fullMock(), userSession, remoteLogger)
    }

    @Test
    fun should_observe() {
        // Given
        val mock = mock<AppVersionInfos>()
        given(repository.getVersionInfos(any())).willReturn(Single.fromObservable(Observable.just(mock)))

        // Then
        viewModel.observeAppVersionInfos()
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertValue(mock)
    }

    @Test
    fun should_log_not_found_status() {
        // Given
        val expected = AppVersionInfos(AppVersionInfos.Status.NOT_FOUND, "version", "url", null)
        given(repository.getVersionInfos(any())).willReturn(Single.create<AppVersionInfos> { emitter -> emitter.onSuccess(expected) })
        // Then
        viewModel.observeAppVersionInfos()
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
        viewModel.observeAppVersionInfos()
                .test()
                .assertNotComplete()
                .assertError(Exception::class.java)
                .assertNoValues()
        then(remoteLogger).should(never()).log(any())
    }

    @Test
    fun should_not_be_fresh_visitor_when_signed_in() {
        // Given
        given(userSession.isSignedIn()).willReturn(true)
        // Then
        Truth.assertThat(viewModel.isFreshVisitor).isFalse()
    }

    @Test
    fun should_not_be_fresh_visitor_when_contains_store() {
        // Given
        given(userSession.isSignedIn()).willReturn(false)
        given(userLocalStoreRepository.hasLocalStore()).willReturn(true)
        // Then
        Truth.assertThat(viewModel.isFreshVisitor).isFalse()
    }

    @Test
    fun should_be_fresh_visitor_otherwise() {
        // Given
        given(userSession.isSignedIn()).willReturn(false)
        given(userLocalStoreRepository.hasLocalStore()).willReturn(false)
        // Then
        Truth.assertThat(viewModel.isFreshVisitor).isTrue()
    }
}