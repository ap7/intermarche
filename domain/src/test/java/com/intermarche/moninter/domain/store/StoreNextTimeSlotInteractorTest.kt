package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.PeriodType.NORMAL
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import junit.framework.Assert.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runBlockingTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class StoreNextTimeSlotInteractorTest {

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    lateinit var storeRepository: StoreRepository

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    lateinit var interactor: StoreNextTimeSlotInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = StoreNextTimeSlotInteractor(storeRepository, storesManager)
    }

    @Test
    fun should_get_next_time_slot() = runBlockingTest {
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(Data.store)))
        given(storeRepository.getNextTimeSlot(Data.store.id)).willReturn(Result.success(listOf(timeSlot)))

        val res = interactor.getNextTimeSlots()

        assertEquals(listOf(timeSlot), res)
    }

    @Test
    fun should_return_empty_when_no_drive_store() = runBlockingTest {
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))

        val res = interactor.getNextTimeSlots()

        assertEquals(emptyList<NextTimeSlot>(), res)
    }

    @Test
    fun should_return_empty_when_error() = runBlockingTest {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(Data.store)))
        given(storeRepository.getNextTimeSlot(any(), any()))
            .willReturn(Result.failure(RuntimeException("Test error")))

        // When
        val res = interactor.getNextTimeSlots()

        // Then
        assertEquals(emptyList<NextTimeSlot>(), res)
    }

    private val timeSlot = NextTimeSlot(
        timeSlot = TimeSlot(
            start = ZonedDateTime.now(),
            end = ZonedDateTime.now().plusHours(2),
            id = 1223,
            fees = 1.0,
            type = NORMAL,
            status = Status.AVAILABLE,
            freeShipping = false, rayonTimeSlots = emptyList(),
            minFees = null
        ),
        accessMode = DRIVE
    )
}
