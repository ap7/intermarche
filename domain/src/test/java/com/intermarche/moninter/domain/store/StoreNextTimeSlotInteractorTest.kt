package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.PeriodType.NORMAL
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class StoreNextTimeSlotInteractorTest {

    @Mock lateinit var storesManager: UserStoresManager
    @Mock lateinit var storeRepository: StoreRepository

    lateinit var interactor: StoreNextTimeSlotInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = StoreNextTimeSlotInteractor(storeRepository, storesManager)
    }

    @Test
    fun should_get_next_time_slot() {
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(Data.store)))
        given(storeRepository.getNextTimeSlot(Data.store.id)).willReturn(Single.just(timeSlot))

        val observer = interactor.execute().test()

        observer.assertComplete()
                .assertValue(some(timeSlot))

    }

    @Test
    fun should_return_optional_empty_when_no_drive_store() {
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))

        val observer = interactor.execute().test()

        observer.assertNoErrors()
                .assertValue(empty())
    }

    @Test
    fun should_update_after_error_when_store_changes() {
        // Given
        val storeStatus = BehaviorSubject.create<StoreStatus>()
        given(storesManager.observeStoreStatus()).willReturn(storeStatus)
        given(storeRepository.getNextTimeSlot(any(), any()))
                .willReturn(Single.error(RuntimeException("Test error")))
                .willReturn(Single.just(timeSlot))

        // When
        val test = interactor.execute().test()
        storeStatus.onNext(StorePresent(Data.store))
        storeStatus.onNext(StorePresent(Data.store.copy(id = "AnotherId")))

        // Then
        test.assertValueCount(2)
                .assertValueAt(0) { it == empty<NextTimeSlot>() }
                .assertValueAt(1) { it == some(timeSlot) }

    }

    @Test
    fun should_update_when_retry() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.create { emitter -> emitter.onNext(StorePresent(Data.store)) })
        given(storeRepository.getNextTimeSlot(any(), any()))
                .willReturn(Single.error(RuntimeException("Test error")))
                .willReturn(Single.just(timeSlot))

        val retry = PublishSubject.create<Unit>()

        // When
        val test = interactor.execute(retry).test()
        retry.onNext(Unit)

        // Then
        test.assertValueCount(2)
                .assertValueAt(0) { it == empty<NextTimeSlot>() }
                .assertValueAt(1) { it == some(timeSlot) }

    }

    private val timeSlot = NextTimeSlot(timeSlot = TimeSlot(start = ZonedDateTime.now(),
                                                            end = ZonedDateTime.now().plusHours(2),
                                                            id = 1223,
                                                            fees = 1.0,
                                                            type = NORMAL,
                                                            status = Status.AVAILABLE,
                                                            freeShipping = false, rayonTimeSlots = emptyList()),
                                        accessMode = DRIVE)
}