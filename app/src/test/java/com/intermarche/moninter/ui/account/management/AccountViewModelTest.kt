package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountViewModelTest {

    @Mock private lateinit var userSession: UserSession
    @Mock private lateinit var userProfile: UserProfile
    @Mock
    private lateinit var syncAccountInteractor: SyncAccountInteractor
    @Mock private lateinit var appLifecycleSyncer: AppLifecycleSyncer
    @Mock private lateinit var itmConnectProvider: ItmConnectProvider

    lateinit var viewModel: AccountViewModel

    @Before
    fun before() {
        viewModel = AccountViewModel(userSession, userProfile, appLifecycleSyncer, itmConnectProvider, syncAccountInteractor)
    }

    @Test
    fun should_sign_out_trigger_sync() {
        //given
        given(userSession.signOut()).willReturn(Completable.complete())
        //when
        viewModel.signOut()
        //then
        verify(appLifecycleSyncer, once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.SignOut()))
    }

    @Test
    fun should_sign_out_trigger_sync_on_failure() {
        //given
        given(userSession.signOut()).willReturn(Completable.error(Throwable()))
        //when
        viewModel.signOut()
        //then
        verify(appLifecycleSyncer, once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.SignOut()))
    }

    @Test
    fun should_sign_out_delegate_to_user_session() {
        //given
        given(userSession.signOut()).willReturn(Completable.complete())
        //when
        viewModel.signOut()
        //then
        then(userSession).should(once()).signOut()
    }

    @Test
    fun should_fire_and_forget_accountSync_when_requestAccountSync() {
        // Given
        given(syncAccountInteractor.doSync()).willReturn(Completable.complete())

        // When
        viewModel.requestSync().test()

        // Then
        verify(syncAccountInteractor).doSync()

    }

}
