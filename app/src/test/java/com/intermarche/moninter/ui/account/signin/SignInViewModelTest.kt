package com.intermarche.moninter.ui.account.signin

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.core.StoreUpdatesTracker
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations


class SignInViewModelTest {

    @Mock private lateinit var userSession: UserSession
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var appLifecycleSyncer: AppLifecycleSyncer
    @Mock private lateinit var storeUpdatesTracker: StoreUpdatesTracker

    private lateinit var viewModel: SignInViewModel
    private lateinit var storeUpdatesBehavior: BehaviorSubject<Boolean>

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        storeUpdatesBehavior = BehaviorSubject.createDefault<Boolean>(false)
        given(storeUpdatesTracker.observeUpdatesSubject()).willAnswer { storeUpdatesBehavior }
        viewModel = SignInViewModel(userSession, userProfile, appLifecycleSyncer, storeUpdatesTracker)
    }

    @Test
    fun should_observe_sign_in_with_no_store_update() {
        //given
        given(userSession.signIn(any(), any())).willAnswer { Completable.complete() }
        //when
        viewModel.signIn("email", "password").test()
                //then
                .assertValueAt(0) { !it }
                .assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_observe_sign_in_with_store_update() {
        //given
        given(storeUpdatesTracker.observeUpdatesSubject()).willAnswer { BehaviorSubject.createDefault<Boolean>(true) }
        given(userSession.signIn(any(), any())).willAnswer { Completable.complete() }
        //when
        viewModel.signIn("email", "password").test()
                //then
                .assertValueAt(0) { it }
                .assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_sign_in_fail() {
        //given
        val signInThrowable = Throwable()
        given(userSession.signIn(any(), any())).willAnswer { Completable.error(signInThrowable) }
        //when
        viewModel.signIn("email", "password").test()
                //then
                .assertError(signInThrowable)
    }

    @Test
    fun should_propagate_error_to_store_updates_when_sign_in_fails() {
        //given
        val signInThrowable = Throwable()
        given(userSession.signIn(any(), any())).willAnswer { Completable.error(signInThrowable) }
        //when
        viewModel.signIn("email", "password").test()
        //then
        storeUpdatesBehavior.test()
                .onError(signInThrowable)
    }

    @Test
    fun should_not_trigger_sync_when_sign_in_fails() {
        //given
        given(userSession.signIn(any(), any())).willAnswer { Completable.error(Throwable()) }
        //when
        viewModel.signIn("email", "password").test()
        //then
        verify(appLifecycleSyncer, never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.SignIn()))
    }

    @Test
    fun should_trigger_sync_when_sign_in_succeeds() {
        //given
        given(userSession.signIn(any(), any())).willAnswer { Completable.complete() }
        //when
        viewModel.signIn("email", "password").test()
        //then
        verify(appLifecycleSyncer, once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.SignIn()))
    }

    @Test
    fun should_display_onboarding() {
        // given
        given(userProfile.shouldShowOnboarding()).willReturn(true)

        // then
        assertThat(viewModel.shouldShowOnboarding()).isTrue()
    }


}