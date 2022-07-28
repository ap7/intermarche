package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import junit.framework.Assert.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class StoreNextTimeSlotInteractorTest {
    @Mock
    lateinit var storeRepository: StoreRepository

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    lateinit var interactor: StoreNextTimeSlotInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = StoreNextTimeSlotInteractor(storeRepository)
    }

    @Test
    fun should_get_next_time_slot() = runTest {
        given(storeRepository.getNextTimeSlot(Data.store.id)).willReturn(Result.success(listOf(Data.timeSlot)))

        val res = interactor.getNextTimeSlots(storeId = Data.store.id)

        assertEquals(listOf(Data.timeSlot), res)
    }

    @Test
    fun should_return_empty_when_no_drive_store() = runTest {
        val res = interactor.getNextTimeSlots(null)

        assertEquals(emptyList<NextTimeSlot>(), res)
    }

    @Test
    fun should_return_empty_when_error() = runTest {
        // Given
        given(storeRepository.getNextTimeSlot(any(), any()))
            .willReturn(Result.failure(RuntimeException("Test error")))

        // When
        val res = interactor.getNextTimeSlots(Data.store.id)

        // Then
        assertEquals(emptyList<NextTimeSlot>(), res)
    }
}
