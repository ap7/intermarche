package com.intermarche.moninter.ui.stickers

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardInvalidException
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardIsSenderException
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardUnknownException
import com.intermarche.moninter.domain.stickers.StickersUseCase.StickerQuantityExceededException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.eq
import io.reactivex.Completable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShareStickersViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    lateinit var stickersUseCase: StickersUseCase

    @Mock
    lateinit var tagManager: TagManager

    private lateinit var viewModel: ShareStickersViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
    }

    @Test
    fun should_display_operation_infos() {
        // Given
        val operation = Data.stickersOperation

        // When
        viewModel = ShareStickersViewModel(operation, stickersUseCase, tagManager)

        // Then
        assertEquals("Pour faire de bons plats, collectionnez de bons plats.", viewModel.title)
        assertEquals("PYREX", viewModel.shortName)
        assertEquals("01/01/2021", viewModel.periodStart)
        assertEquals("31/03/2021", viewModel.periodEnd)
        assertEquals(
            "https://images.ctfassets.net/26cqtpvnd0cd/SdqZ1GWMwOYINEux0ugmh/445ac1490d36a014a2b3b260719ce971/pyrexx80.png",
            viewModel.logoUrl,
        )
        assertEquals("5", viewModel.count)
        assertEquals(R.string.stickers_item_counter_label, viewModel.countLabelRes)
    }

    @Test
    fun should_allow_validate_when_form_valid() {
        // Given
        val operation = Data.stickersOperation
        val recipientCardNumber = "1234567890123456789"

        viewModel = ShareStickersViewModel(operation, stickersUseCase, tagManager)
        viewModel.isCTAActive.observeForever { }

        // When
        viewModel.recipientCardNumber.value = recipientCardNumber
        viewModel.stickersQuantity.value = "2"
        viewModel.consent.value = true

        // Then
        assertTrue(viewModel.isCTAActive.value == true)
    }

    @Test
    fun should_error_when_card_format_invalid() {
        val operation = Data.stickersOperation

        viewModel = ShareStickersViewModel(operation, stickersUseCase, tagManager)
        viewModel.isCTAActive.observeForever { }
        viewModel.recipientCardError.observeForever { }

        viewModel.stickersQuantity.value = "2"
        viewModel.consent.value = true

        var recipientCardNumber = "12"

        // When
        viewModel.recipientCardNumber.value = recipientCardNumber

        // Then
        assertEquals(R.string.stickers_share_error_card_format, viewModel.recipientCardError.value)
//        assertFalse(viewModel.isCTAActive.value == true)

        // Given
        recipientCardNumber = "123456789A123456789"

        // When
        viewModel.recipientCardNumber.value = recipientCardNumber

        // Then
        assertEquals(R.string.stickers_share_error_card_format, viewModel.recipientCardError.value)
        assertFalse(viewModel.isCTAActive.value == true)
    }

    @Test
    fun should_error_when_quantity_format_invalid() {
        val operation = Data.stickersOperation

        viewModel = ShareStickersViewModel(operation, stickersUseCase, tagManager)
        viewModel.isCTAActive.observeForever { }
        viewModel.stickersQuantityError.observeForever { }

        viewModel.recipientCardNumber.value = "123456789A123456789"
        viewModel.consent.value = true

        var quantity = "0"

        // When
        viewModel.stickersQuantity.value = quantity

        // Then
        assertEquals(
            R.string.stickers_share_error_quantity_zero,
            viewModel.stickersQuantityError.value,
        )
//        assertFalse(viewModel.isCTAActive.value == true)

        // Given
        quantity = "az"

        // When
        viewModel.stickersQuantity.value = quantity

        // Then
        assertEquals(
            R.string.stickers_share_error_quantity_format,
            viewModel.stickersQuantityError.value,
        )
        assertFalse(viewModel.isCTAActive.value == true)
    }

    @Test
    fun should_close_and_display_message_on_share_success() {
        // Given
        val operation = Data.stickersOperation
        given(
            stickersUseCase.shareStickers(
                eq(operation),
                eq("1234567890123456789"),
                eq(2),
                eq(true),
            ),
        )
            .willReturn(Completable.complete())
        viewModel = ShareStickersViewModel(operation, stickersUseCase, tagManager)

        viewModel.recipientCardNumber.value = "1234567890123456789"
        viewModel.stickersQuantity.value = "2"
        viewModel.consent.value = true

        viewModel.isCTAActive.observeForever { }

        // When
        viewModel.onClickGiveStickers(null)

        // Then

        val event = viewModel.actionFinishSuccess.getEventValue()
        assertEquals(R.string.stickers_share_done, event?.first)
        assertEquals("2", event?.second)
    }

    @Test
    fun should_show_error_on_share_errors() {
        // Given
        val operation = Data.stickersOperation

        viewModel = ShareStickersViewModel(operation, stickersUseCase, tagManager)

        viewModel.recipientCardNumber.value = "1234567890123456789"
        viewModel.stickersQuantity.value = "2"
        viewModel.consent.value = true

        viewModel.isCTAActive.observeForever { }

        given(
            stickersUseCase.shareStickers(
                eq(operation),
                eq("1234567890123456789"),
                eq(2),
                eq(true),
            ),
        )
            .willReturn(Completable.error(RecipientCardUnknownException("1234567890123456789")))

        // When
        viewModel.onClickGiveStickers(null)

        // Then
        var event = viewModel.error.getEventValue()
        assertEquals(R.string.stickers_share_error_card_unknown, event?.first)
        assertEquals("1234567890123456789", event?.second)

        // Given
        given(
            stickersUseCase.shareStickers(
                eq(operation),
                eq("1234567890123456789"),
                eq(2),
                eq(true),
            ),
        )
            .willReturn(Completable.error(RecipientCardInvalidException("1234567890123456789")))

        // When
        viewModel.onClickGiveStickers(null)

        // Then
        event = viewModel.error.getEventValue()
        assertEquals(R.string.stickers_share_error_card_invalid, event?.first)
        assertEquals("1234567890123456789", event?.second)

        // Given
        given(
            stickersUseCase.shareStickers(
                eq(operation),
                eq("1234567890123456789"),
                eq(2),
                eq(true),
            ),
        )
            .willReturn(Completable.error(StickerQuantityExceededException()))

        // When
        viewModel.onClickGiveStickers(null)

        // Then
        event = viewModel.error.getEventValue()
        assertEquals(R.string.stickers_share_error_quantity_exceeded, event?.first)

        // Given
        given(
            stickersUseCase.shareStickers(
                eq(operation),
                eq("1234567890123456789"),
                eq(2),
                eq(true),
            ),
        )
            .willReturn(Completable.error(RecipientCardIsSenderException()))

        // When
        viewModel.onClickGiveStickers(null)

        // Then
        event = viewModel.error.getEventValue()
        assertEquals(R.string.stickers_share_error_card_recipient_is_sender, event?.first)
    }

    @Test
    fun should_close_and_display_error_on_share_technial_error() {
        // Given
        val operation = Data.stickersOperation
        given(
            stickersUseCase.shareStickers(
                eq(operation),
                eq("1234567890123456789"),
                eq(2),
                eq(true),
            ),
        )
            .willReturn(Completable.error(Exception()))
        viewModel = ShareStickersViewModel(operation, stickersUseCase, tagManager)

        viewModel.recipientCardNumber.value = "1234567890123456789"
        viewModel.stickersQuantity.value = "2"
        viewModel.consent.value = true

        viewModel.isCTAActive.observeForever { }

        // When
        viewModel.onClickGiveStickers(null)

        // Then

        val event = viewModel.actionFinishError.getEventValue()
        assertEquals(R.string.stickers_share_error_send, event)
    }
}
