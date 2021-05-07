package com.intermarche.moninter.domain.auth


import com.intermarche.moninter.domain.OnlinePreferences

import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.utils.eq
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ManageAuthUseCaseTest {

    @Mock lateinit var authRepository: AuthRepository
    @Mock lateinit var authStateManager: AuthStateRepository
    @Mock lateinit var syncAccountService: SyncAccountService
    @Mock lateinit var cartSyncer: ShoppingCartSyncer
    @Mock lateinit var onlinePreferences: OnlinePreferences

    lateinit var useCase: ManageAuthUseCase

    @Before
    fun setup() {
        useCase = ManageAuthUseCase(authRepository, authStateManager, syncAccountService, cartSyncer, onlinePreferences)
    }

    @Test
    fun should_fetch_service_config_from_repository() {
        // Given
        val config = AuthServiceConfiguration(null, "")
        given(authRepository.fetchServiceConfiguration()).willReturn(Single.just(config))

        // When
        val res = useCase.updateServiceConfiguration().test()

        // Then
        res.assertValue(config)

    }

    @Test
    fun should_syncaccount_and_sync_cart_when_load_data() {
        // Given
        given(syncAccountService.syncUserInfo()).willReturn(Completable.complete())

        // When
        val res = useCase.loadDataOnConnect().test()

        // Then
        verify(cartSyncer).notifyChange()
        res.assertComplete()
    }

    @Test
    fun should_getEndSession_from_stateManager() {
        // Given
        val endSessionUrl = "https://endsession.url"
        given(authStateManager.getEndSessionUrl()).willReturn(endSessionUrl)

        // When
        val res = useCase.getEndSessionUrl()

        // Then
        assertEquals(endSessionUrl, res)
    }

    @Test
    fun should_update_config_fetch_and_save() {
        // Given
        val config = AuthServiceConfiguration(null, "")
        given(authRepository.fetchServiceConfiguration()).willReturn(Single.just(config))

        // When
        val res = useCase.updateAuthConfig().test()


        // Then
        verify(authStateManager).updateServiceConfig(eq(config))
        res.assertComplete()
    }

    @Test
    fun should_ask_for_signout_when_not_authorized_and_have_account() {
        // Given
        given(authStateManager.isAuthorized()).willReturn(Observable.just(false))
        given(onlinePreferences.containsAccount()).willReturn(true)

        // When
        val res = useCase.shouldSignout().test()

        // Then
        res.assertValueCount(1)
        res.assertValue(Unit)
    }

    @Test
    fun should_dispatch_once_ask_for_signout() {
        // Given
        val isAuthorizedObservable = BehaviorSubject.createDefault(true)
        given(authStateManager.isAuthorized()).willReturn(isAuthorizedObservable)
        given(onlinePreferences.containsAccount()).willReturn(true)

        // When
        val res = useCase.shouldSignout().test()

        isAuthorizedObservable.onNext(true)

        // Then
        res.assertValueCount(0)


        // When
        isAuthorizedObservable.onNext(false)
        isAuthorizedObservable.onNext(false)

        // Then
        res.assertValueCount(1)
        res.assertValue(Unit)
    }
}