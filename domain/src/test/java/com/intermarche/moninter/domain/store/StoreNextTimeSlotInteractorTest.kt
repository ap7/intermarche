package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.PeriodType.NORMAL
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class StoreNextTimeSlotInteractorTest {

    @Mock lateinit var userProfile: UserProfile
    @Mock lateinit var storeRepository: StoreRepository

    lateinit var interactor: StoreNextTimeSlotInteractor

    @Before
    fun setUp() {
        interactor = StoreNextTimeSlotInteractor(userProfile, storeRepository)
    }

    @Test
    fun should_get_next_time_slot() {
        given(userProfile.getDriveStore()).willReturn(Data.store)
        given(storeRepository.getNextTimeSlot(Data.store.id)).willReturn(Single.just(timeSlot))

        val observer = interactor.execute().test()

        observer.assertComplete()
                .assertValue(timeSlot)

    }

    @Test
    fun should_throw_exception_when_no_drive_store() {
        given(userProfile.getDriveStore()).willReturn(null)

        val observer = interactor.execute().test()

        observer.assertError(IllegalStateException::class.java)
    }


    private val timeSlot = NextTimeSlot(timeSlot = TimeSlot(start = ZonedDateTime.now(),
                                                            end = ZonedDateTime.now().plusHours(2),
                                                            id = 1223,
                                                            fees = 1.0,
                                                            type = NORMAL,
                                                            status = Status.AVAILABLE,
                                                            freeShipping = false),
                                        accessMode = DRIVE)
}