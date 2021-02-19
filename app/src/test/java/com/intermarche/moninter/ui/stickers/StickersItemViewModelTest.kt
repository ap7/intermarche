package com.intermarche.moninter.ui.stickers

import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.BURN_ONLY
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.EARN
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.END_OF_EARN
import junit.framework.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class StickersItemViewModelTest {

    lateinit var viewModel: StickersItemViewModel

    @Test
    fun should_expose_model_data() {
        // Given
        val operation = Data.stickersOperation

        // When
        viewModel = StickersItemViewModel(operation)

        // Then
        assertEquals(operation.title, viewModel.title)
        assertEquals(operation.startDate, viewModel.periodStart)
        assertEquals(operation.burnEndDate, viewModel.periodEnd)
        assertEquals(operation.logoUrl, viewModel.logoUrl)
        assertEquals(operation.title, viewModel.title)
    }

    @Test
    fun should_display_green_icon_when_earn_status() {
        // Given
        val operation = Data.stickersOperation.copy(status = EARN, earnCountDown = 3)

        // When
        viewModel = StickersItemViewModel(operation)

        // Then
        assertEquals(R.drawable.ic_time_remaining_ok, viewModel.countDownIconRes)
        assertEquals(R.string.stickers_item_countdown_earn, viewModel.countDownLabelRes)
        assertEquals("3", viewModel.countDownDays)
    }

    @Test
    fun should_display_orange_icon_when_end_earn_status() {
        // Given
        val operation = Data.stickersOperation.copy(status = END_OF_EARN, earnCountDown = 1)

        // When
        viewModel = StickersItemViewModel(operation)

        // Then
        assertEquals(R.drawable.ic_time_remaining_warning, viewModel.countDownIconRes)
        assertEquals(R.string.stickers_item_countdown_earn_one, viewModel.countDownLabelRes)
        assertEquals("1", viewModel.countDownDays)
    }

    @Test
    fun should_display_red_icon_when_burn_status() {
        // Given
        val operation = Data.stickersOperation.copy(status = BURN_ONLY, burnCountDown = 1)

        // When
        viewModel = StickersItemViewModel(operation)

        // Then
        assertEquals(R.drawable.ic_time_remaining_error, viewModel.countDownIconRes)
        assertEquals(R.string.stickers_item_countdown_burn_one, viewModel.countDownLabelRes)
        assertEquals("1", viewModel.countDownDays)
    }

    @Test
    fun should_display_balance() {
        // Given
        val operation = Data.stickersOperation.copy(balance = 1)

        // When
        viewModel = StickersItemViewModel(operation)

        // Then
        assertEquals(R.string.stickers_item_counter_label_one, viewModel.countLabelRes)
        assertEquals("1", viewModel.count)
    }

    @Test
    fun should_display_balance_plural() {
        // Given
        val operation = Data.stickersOperation.copy(balance = 3)

        // When
        viewModel = StickersItemViewModel(operation)

        // Then
        assertEquals(R.string.stickers_item_counter_label, viewModel.countLabelRes)
        assertEquals("3", viewModel.count)
    }
}