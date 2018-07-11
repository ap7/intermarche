package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Observable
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
    @Mock private lateinit var syncAccountInteractor: SyncAccountInteractor
    @Mock private lateinit var appLifecycleSyncer: AppLifecycleSyncer
    @Mock private lateinit var itmConnectProvider: ItmConnectProvider
    @Mock private lateinit var storesManager: UserStoresManager

    lateinit var viewModel: AccountViewModel

    private val store = Data().domain.store
    private val storeStatusNotPresent = UserShouldChoose
    private val storeStatusPresent = StorePresent(store)

    @Before
    fun before() {
        viewModel = AccountViewModel(userSession, userProfile, storesManager, appLifecycleSyncer, itmConnectProvider, syncAccountInteractor)
    }

    @Test
    fun should_sign_out_trigger_sync() {
        //given
        given(appLifecycleSyncer.observeLifecycleEventResult()).willReturn(Observable.just(AppLifecycleSyncer.Event.SignOut().apply { consumeEvent() }))
        //when
        viewModel.signOut().test()
        //then
        verify(appLifecycleSyncer, once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.SignOut()))
    }

    @Test
    fun should_filter_non_sign_out_events() {
        //given
        val nonSignOutEvent: Observable<AppLifecycleSyncer.Event> = Observable.create { emitter -> emitter.onNext(AppLifecycleSyncer.Event.SignIn()) }
        given(appLifecycleSyncer.observeLifecycleEventResult()).willReturn(nonSignOutEvent)
        //when
        viewModel.signOut().test()
        //then
        verify(userSession, never()).signOut()
    }

    @Test
    fun should_filter_not_done_sign_out_events() {
        //given
        val signOutNotDoneEvent: Observable<AppLifecycleSyncer.Event> = Observable.create { emitter -> emitter.onNext(AppLifecycleSyncer.Event.SignOut()) }
        given(appLifecycleSyncer.observeLifecycleEventResult()).willReturn(signOutNotDoneEvent)
        //when
        viewModel.signOut().test()
        //then
        verify(userSession, never()).signOut()
    }

    @Test
    fun should_observe_only_done_sign_out_event() {
        //given
        val signOutAndDoneEvent: Observable<AppLifecycleSyncer.Event> = Observable.just(AppLifecycleSyncer.Event.SignOut().apply { consumeEvent() })
        given(appLifecycleSyncer.observeLifecycleEventResult()).willReturn(signOutAndDoneEvent)
        //when
        viewModel.signOut().test()
        //then
        verify(userSession, once()).signOut()
    }

    @Test
    fun should_observe_only_first_done_sign_out_event_and_complete() {
        //given
        val signOutAndDoneEvent: Observable<AppLifecycleSyncer.Event> = Observable.just(AppLifecycleSyncer.Event.SignOut().apply { consumeEvent() })
        given(appLifecycleSyncer.observeLifecycleEventResult()).willReturn(signOutAndDoneEvent)
        //when
        viewModel.signOut().test()
                //then
                .assertComplete()
                .assertNoErrors()
    }

    @Test
    fun should_safe_fail_if_no_sync_done_event() {
        //given
        given(appLifecycleSyncer.observeLifecycleEventResult()).willReturn(Observable.empty())
        //when
        viewModel.signOut().test()
                //then
                .assertError { it is NoSuchElementException }
    }

    @Test
    fun should_sign_out_even_when_no_sync_done_event() {
        //given
        given(appLifecycleSyncer.observeLifecycleEventResult()).willReturn(Observable.empty())
        //when
        viewModel.signOut().test()
                //then
                .assertError { it is NoSuchElementException }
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

    @Test
    fun should_simply_map_store_status_for_UI() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(storeStatusNotPresent, storeStatusPresent))

        // When
        val storeStatus = viewModel.observeStoreStatus().test()

        // Then
        storeStatus.assertValueCount(2)
                .assertValueAt(0) { it == storeStatusNotPresent }
                .assertValueAt(1) { it == storeStatusPresent }
    }


}
