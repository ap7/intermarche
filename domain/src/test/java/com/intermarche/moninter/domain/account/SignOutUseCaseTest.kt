package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.auth.AuthStateRepository
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SignOutUseCaseTest {
    @Mock
    lateinit var authStateManager: AuthStateRepository

    @Mock
    lateinit var syncAccountService: SyncAccountService

    @Mock
    lateinit var cartSyncer: ShoppingCartSyncer

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    @Mock
    lateinit var localPreferences: LocalPreferences

    @Mock
    lateinit var userSession: UserSession

    @Mock
    lateinit var syncAccountInteractor: SyncAccountInteractor

    @Mock
    lateinit var loyaltyRepository: LoyaltyRepository

    lateinit var useCase: SignOutUseCase

    @Before
    fun setup() {
        useCase = SignOutUseCase(
            authStateManager,
            onlinePreferences,
            localPreferences,
            userSession,
            syncAccountInteractor,
            loyaltyRepository
        )
    }

    @Test
    fun should_getEndSession_from_stateManager() {
        // Given
        val endSessionUrl = "https://endsession.url"
        BDDMockito.given(authStateManager.getEndSessionUrl()).willReturn(endSessionUrl)

        // When
        val res = useCase.getEndSessionUrl()

        // Then
        Assert.assertEquals(endSessionUrl, res)
    }

    @Test
    fun should_ask_for_signout_when_not_authorized_and_have_account() {
        // Given
        BDDMockito.given(authStateManager.observesAuthorized()).willReturn(Observable.just(false))
        BDDMockito.given(onlinePreferences.containsAccount()).willReturn(true)

        // When
        val res = useCase.shouldSignOut().test()

        // Then
        res.assertValueCount(1)
        res.assertValue(Unit)
    }

    @Test
    fun should_dispatch_once_ask_for_signout() {
        // Given
        val isAuthorizedObservable = BehaviorSubject.createDefault(true)
        BDDMockito.given(authStateManager.observesAuthorized()).willReturn(isAuthorizedObservable)
        BDDMockito.given(onlinePreferences.containsAccount()).willReturn(true)

        // When
        val res = useCase.shouldSignOut().test()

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

    @Test
    fun should_signout_when_infos_not_available() {
        given(onlinePreferences.getAuthProfile()).willReturn(null)
        given(onlinePreferences.getAccount()).willReturn(null)

        // When
        val res = useCase.doSignOut().test()

        // Then
        res.assertValue(SignOutInfos(null, null))
    }

    @Test
    fun should_signout_from_components() {
        given(onlinePreferences.getAuthProfile()).willReturn(null)
        given(onlinePreferences.getAccount()).willReturn(null)

        // When
        val res = useCase.doSignOut().test()

        // Then
        verify(userSession).signOut()
        verify(syncAccountInteractor).reinitCache()
        verify(localPreferences).removeLsUpdateRequest()
    }
}
