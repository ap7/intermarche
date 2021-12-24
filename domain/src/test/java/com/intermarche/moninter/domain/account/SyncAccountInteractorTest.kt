package com.intermarche.moninter.domain.account

import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import io.reactivex.Completable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.eq
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.Duration
import org.threeten.bp.temporal.ChronoUnit

@RunWith(MockitoJUnitRunner::class)
class SyncAccountInteractorTest {

    @Mock
    private lateinit var syncAccountService: SyncAccountService
    lateinit var interactor: SyncAccountInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = SyncAccountInteractor(syncAccountService, Duration.of(100, ChronoUnit.MILLIS))
    }

    @Test
    fun should_invoke_refresh_when_not_called_already() {
        // Given
        given(syncAccountService.syncUserInfo(any())).willReturn(Completable.complete())

        // When
        interactor.doSync().test()

        // Then
        verify(syncAccountService, once()).syncUserInfo(eq(false))
    }

    @Test
    fun should_fail_when_itmService_failed() {
        // Given
        given(syncAccountService.syncUserInfo(any())).willReturn(
            Completable.error(
                RuntimeException(
                    "Test error"
                )
            )
        )

        // When
        val test = interactor.doSync().test()

        // Then
        test.assertError { it is RuntimeException }
        verify(syncAccountService, once()).syncUserInfo(eq(false))
    }

    @Test
    fun should_call_once_when_user_calls_twice_in_less_than_throttle_duration() {
        // Given
        given(syncAccountService.syncUserInfo(any())).willReturn(Completable.complete())

        // When
        interactor.doSync().test()
        interactor.doSync().test()

        // Then
        verify(syncAccountService, once()).syncUserInfo(eq(false))
    }

    @Test
    fun should_call_twice_when_user_calls_twice_in_more_than_throttle_duration() {
        // Given
        given(syncAccountService.syncUserInfo(any())).willReturn(Completable.complete())

        // When
        interactor.doSync().test()
        Thread.sleep(200)
        interactor.doSync().test()

        // Then
        verify(syncAccountService, twice()).syncUserInfo(eq(false))
    }

    @Test
    fun should_attach_to_ongoing_completable_when_1_call_is_still_running() {
        // Given
        val remote =
            BehaviorSubject.create<Unit>() // Create a remote to trigger completion when we want it to happen
        val completable = remote.flatMapCompletable { Completable.complete() }
        given(syncAccountService.syncUserInfo(any())).willReturn(completable)

        // When
        val c1 = interactor.doSync().test()
        val c2 = interactor.doSync().test()
        remote.onComplete() // Trigger completion
        val c3 = interactor.doSync().test()

        // Then
        verify(syncAccountService, once()).syncUserInfo(eq(false))
        c1.assertComplete()
        c2.assertComplete()
        c3.assertComplete()
    }
}
