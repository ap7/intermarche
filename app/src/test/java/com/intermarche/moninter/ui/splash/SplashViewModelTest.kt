package com.intermarche.moninter.ui.splash

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test

class SplashViewModelTest {

    lateinit var viewModel: SplashViewModel
    lateinit var repository: AppVersioningRepository
    lateinit var localPreferences: LocalPreferences
    lateinit var userSession: UserSession

    @Before
    fun before() {
        repository = mock()
        localPreferences = mock()
        userSession = mock()
        viewModel = SplashViewModel(repository, fullMock(), localPreferences, userSession)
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
    fun should_not_be_fresh_visitor_when_signed_in() {
        // Given
        given(userSession.isLoggedIn()).willReturn(true)
        given(localPreferences.containsDriveStore()).willReturn(false)
        // Then
        Truth.assertThat(viewModel.isFreshVisitor).isFalse()
    }

    @Test
    fun should_not_be_fresh_visitor_when_contains_store() {
        // Given
        given(userSession.isLoggedIn()).willReturn(false)
        given(localPreferences.containsDriveStore()).willReturn(true)
        // Then
        Truth.assertThat(viewModel.isFreshVisitor).isFalse()
    }

    @Test
    fun should_be_fresh_visitor_otherwise() {
        // Given
        given(userSession.isLoggedIn()).willReturn(false)
        given(localPreferences.containsDriveStore()).willReturn(false)
        // Then
        Truth.assertThat(viewModel.isFreshVisitor).isTrue()
    }
}