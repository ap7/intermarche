package com.intermarche.moninter.ui.stickers

import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.BURN_ONLY
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.EARN
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.END_OF_EARN
import com.intermarche.moninter.utils.eq
import junit.framework.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class StickersItemViewModelTest {

    @Mock
    private lateinit var parentViewModel: StickersViewModel

    @Mock
    private lateinit var tagManager: TagManager

    lateinit var viewModel: StickersItemViewModel

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
    }

    @Test
    fun should_expose_model_data() {
        // Given
        val operation = Data.stickersOperation

        // When
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

        // Then
        assertEquals(operation.title, viewModel.title)
        assertEquals(operation.startDate, viewModel.periodStart)
        assertEquals(operation.earnEndDate, viewModel.periodEnd)
        assertEquals(operation.logoUrl, viewModel.logoUrl)
        assertEquals(operation.title, viewModel.title)
    }

    @Test
    fun should_display_green_icon_when_earn_status() {
        // Given
        val operation = Data.stickersOperation.copy(status = EARN, earnCountDown = 3)

        // When
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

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
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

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
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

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
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

        // Then
        assertEquals(R.string.stickers_item_counter_label_one, viewModel.countLabelRes)
        assertEquals("1", viewModel.count)
    }

    @Test
    fun should_display_balance_plural() {
        // Given
        val operation = Data.stickersOperation.copy(balance = 3)

        // When
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

        // Then
        assertEquals(R.string.stickers_item_counter_label, viewModel.countLabelRes)
        assertEquals("3", viewModel.count)
    }

    @Test
    fun should_go_to_url_when_click_details() {
        // Given
        val operation = Data.stickersOperation.copy(
            shortName = "PYREX",
            landingUrl = "http://landingpyrex",
        )

        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)
        // When

        viewModel.onClickDetails(null)

        // Then
        verify(parentViewModel).openUrl(eq("http://landingpyrex"))
    }

    @Test
    fun should_hide_modalities_when_not_set() {
        // Given
        val operation = Data.stickersOperation.copy(
            shortName = "PYREX",
            modalityUrl = null,
        )

        // When
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

        // Then
        assertFalse(viewModel.isModalityActive)
    }

    @Test
    fun should_hide_digital_data_when_paper() {
        // Given
        val operation = Data.stickersOperation.copy(
            type = StickersOperation.Type.PAPER,
        )

        // When
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

        // Then
        assertFalse(viewModel.digital)
    }

    @Test
    fun should_show_digital_data_when_digital_sticker() {
        // Given
        val operation = Data.stickersOperation.copy(
            type = StickersOperation.Type.DIGITAL,
        )

        // When
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

        // Then
        assertTrue(viewModel.digital)
    }

    @Test
    fun should_go_to_url_when_click_modalities() {
        // Given
        val operation = Data.stickersOperation.copy(
            shortName = "PYREX",
            modalityUrl = "http://modalitiespyrex",
        )

        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)
        // When
        viewModel.onClickModalities(null)

        // Then
        verify(parentViewModel).openUrl(eq("http://modalitiespyrex"))
    }

    @Test
    fun should_go_to_shop_when_click_shop() {
        // Given
        val operation = Data.stickersOperation.copy(
            shortName = "PYREX",
            associatedStoreId = "1234",
        )

        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)
        // When

        viewModel.onClickShop(null)

        // Then
        verify(parentViewModel).goToShop(eq("1234"))
    }

    @Test
    fun should_hide_shop_when_not_set() {
        // Given
        val operation = Data.stickersOperation.copy(
            shortName = "PYREX",
            associatedStoreId = null,
        )

        // When
        viewModel = StickersItemViewModel(operation, parentViewModel, tagManager)

        // Then
        assertFalse(viewModel.isShopActive)
    }
}
