package com.intermarche.moninter.core

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ItmOpeningsExtensionsTest {

    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    val dateToday = LocalDateTime.of(2023, 8, 5, 13, 0)

    val timeOpen = LocalTime.of(8, 0)
    val timeClose = LocalTime.of(18, 0)
    val slotTime = Store.TimeSlot(timeOpen, timeClose)
    val slotDate = Store.DateSlot(dateToday.toLocalDate(), dateToday.toLocalDate())

    val exceptionalOpening = Store.ExceptionalDate(
        Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING,
        date = slotDate,
        isRecurring = false,
        slots = mutableListOf(slotTime),
    )

    val exceptionalClosure = Store.ExceptionalDate(
        Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING,
        date = slotDate,
        isRecurring = false,
        slots = mutableListOf(slotTime),
    )

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
    }

    @Test
    fun should_match_dateslot_with_now() {
        val result = slotDate.isCurrentDateInSlotDate(dateToday)
        Assert.assertTrue(result)
    }

    @Test
    fun should_not_match_dateslot_with_now() {
        val result = slotDate.isCurrentDateInSlotDate(dateToday.plusDays(2L))
        Assert.assertFalse(result)
    }

    @Test
    fun should_match_timeslot_with_now() {
        val result = slotTime.isCurrentTimeInSlotTime(dateToday)
        Assert.assertTrue(result)
    }

    @Test
    fun should_not_match_timeslot_with_now() {
        val result = slotTime.isCurrentTimeInSlotTime(dateToday.plusHours(8L))
        Assert.assertFalse(result)
    }

    @Test
    fun should_match_timeslots_with_now() {
        val listSlots = listOf(
            Store.TimeSlot(
                LocalTime.of(8, 0),
                LocalTime.of(11, 0),
            ),
            Store.TimeSlot(
                LocalTime.of(12, 0),
                LocalTime.of(18, 0),
            ),
        )
        val result = listSlots.isCurrentTimeInSlotsTime(dateToday)
        Assert.assertTrue(result)
    }

    @Test
    fun should_not_match_timeslots_with_now() {
        val listSlots = listOf(
            Store.TimeSlot(
                LocalTime.of(8, 0),
                LocalTime.of(11, 0),
            ),
            Store.TimeSlot(
                LocalTime.of(14, 0),
                LocalTime.of(18, 0),
            ),
        )
        val result = listSlots.isCurrentTimeInSlotsTime(dateToday)
        Assert.assertFalse(result)
    }

    @Test
    fun should_match_exceptional_date_with_now() {
        val result = exceptionalClosure.isExceptionnalDateNow(dateToday)
        Assert.assertTrue(result)
    }

    @Test
    fun should_not_match_exceptional_date_with_now() {
        val result = exceptionalClosure.isExceptionnalDateNow(dateToday.plusDays(2L))
        Assert.assertFalse(result)
    }

    @Test
    fun should_return_next_exceptional_opening() {
        val listExceptionalDate = listOf(
            Store.ExceptionalDate(
                Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING,
                date = slotDate,
                isRecurring = false,
                slots = mutableListOf(slotTime),
            ),
        )
        val result = listExceptionalDate.getNextExceptionalOpening(dateToday.minusDays(3L))
        Assert.assertNotNull(result)
    }

    @Test
    fun should_not_return_next_exceptional_opening() {
        val listExceptionalDate = listOf(
            Store.ExceptionalDate(
                Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING,
                date = slotDate,
                isRecurring = false,
                slots = mutableListOf(slotTime),
            ),
        )
        val result = listExceptionalDate.getNextExceptionalOpening(dateToday.plusDays(1L))
        Assert.assertNull(result)
    }

    @Test
    fun should_return_next_exceptional_closing() {
        val listExceptionalDate = listOf(
            Store.ExceptionalDate(
                Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING,
                date = slotDate,
                isRecurring = false,
                slots = mutableListOf(slotTime),
            ),
        )
        val result = listExceptionalDate.getNextExceptionalClosing(dateToday.minusDays(3L))
        Assert.assertNotNull(result)
    }

    @Test
    fun should_not_return_next_exceptional_closing() {
        val listExceptionalDate = listOf(
            Store.ExceptionalDate(
                Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING,
                date = slotDate,
                isRecurring = false,
                slots = mutableListOf(slotTime),
            ),
        )
        val result = listExceptionalDate.getNextExceptionalClosing(dateToday.plusDays(1L))
        Assert.assertNull(result)
    }
}
