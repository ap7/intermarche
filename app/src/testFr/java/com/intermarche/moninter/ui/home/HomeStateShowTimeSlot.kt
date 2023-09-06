package com.intermarche.moninter.ui.home

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
@RunWith(MockitoJUnitRunner::class)
class HomeStateShowTimeSlot {

    @Test
    fun should_get_false_in_showTimeSlots_when_neither_lad_time_slot_present_nor_drive() {
        Truth.assertThat(HomeUiState(driveTimeSlot = null, ladTimeSlot = null).showTimeSlots)
            .isFalse()
    }

    @Test
    fun should_get_true_in_showTimeSlots_when_there_is_a_lad_time_slot_but_no_drive() {
        Truth.assertThat(HomeUiState(driveTimeSlot = null, ladTimeSlot = mock()).showTimeSlots)
            .isTrue()
    }

    @Test
    fun should_get_false_in_showTimeSlots_when_there_is_a_drive_time_slot_but_no_lad() {
        Truth.assertThat(HomeUiState(driveTimeSlot = mock(), ladTimeSlot = null).showTimeSlots)
            .isFalse()
    }
}
