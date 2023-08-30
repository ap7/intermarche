package com.intermarche.moninter.ui.stickers

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.onboarding.Highlights.STICKERS_HIGHLIGHT_ONBOARDING
import com.intermarche.moninter.domain.onboarding.Highlights.STICKERS_MANUAL
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
class StickersViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var isHighlightShownUseCase: IsHighlightShownUseCase

    @Mock
    private lateinit var stickersUseCase: StickersUseCase

    private lateinit var viewModel: StickersViewModel

    @Mock
    private lateinit var tagManager: TagManager

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(stickersUseCase.isPilotPdv()).willReturn(Single.just(false))
    }

    @Test
    fun should_show_manual_when_first_start() {
        // Given
        given(isHighlightShownUseCase.canShowHighlight(STICKERS_MANUAL)).willReturn(true)
        given(stickersUseCase.getOperations()).willReturn(Single.just(emptyList()))
        viewModel = StickersViewModel(
            isHighlightShownUseCase,
            stickersUseCase,
            null,
            tagManager,
        )

        // When
        val res = viewModel.isShowManualOnStart

        // Then
        assertTrue(res)

        // Opposite
        // Given
        given(isHighlightShownUseCase.canShowHighlight(STICKERS_MANUAL)).willReturn(false)

        // When
        val res2 = viewModel.isShowManualOnStart
        // Then
        assertFalse(res2)
    }

    @Test
    fun should_show_onboarding_when_first_start() {
        // Given
        given(isHighlightShownUseCase.canShowHighlight(STICKERS_HIGHLIGHT_ONBOARDING)).willReturn(
            true,
        )
        given(stickersUseCase.isPilotPdv()).willReturn(Single.just(true))
        given(stickersUseCase.getOperations()).willReturn(
            Single.just(listOf(Data.stickersOperation)),
        )
        viewModel = StickersViewModel(
            isHighlightShownUseCase,
            stickersUseCase,
            null,
            tagManager,
        )

        // When
        viewModel.hasSeenManual()
        val res = viewModel.actionShowOnboarding

        // Then
        assertNotNull(res.value)
    }

    @Test
    fun should_show_loader_when_requesting() {
        // Given
        val operations = BehaviorSubject.create<List<StickersOperation>>()
        given(stickersUseCase.getOperations()).willReturn(operations.firstOrError())

        // When
        viewModel = StickersViewModel(
            isHighlightShownUseCase,
            stickersUseCase,
            null,
            tagManager,
        )

        // Then
        assertTrue(viewModel.stickers.value?.firstOrNull() is LoaderAutobindedViewModel)
    }

    @Test
    fun should_show_operations() {
        // Given
        given(stickersUseCase.getOperations()).willReturn(
            Single.just(
                listOf(
                    Data.stickersOperation.copy(title = "OP1"),
                    Data.stickersOperation.copy(title = "OP2"),
                ),
            ),
        )

        // When
        viewModel = StickersViewModel(
            isHighlightShownUseCase,
            stickersUseCase,
            null,
            tagManager,
        )

        // Then
        val res = viewModel.stickers.value as List<StickersItemViewModel>
        assertEquals("OP1", res[0].title)
        assertEquals("OP2", res[1].title)
    }

    @Test
    fun should_show_empty_state_when_no_operations() {
        // Given
        given(stickersUseCase.getOperations()).willReturn(Single.just(emptyList()))

        // When
        viewModel = StickersViewModel(
            isHighlightShownUseCase,
            stickersUseCase,
            null,
            tagManager,
        )

        // Then
        val res = viewModel.stickers.value?.firstOrNull() as EmptyStateViewModel

        assertEquals(R.string.stickers_nocampaign_title, res.titleRes)
        assertEquals(drawable.img_stickers_fid, res.imageRes)
        assertEquals(R.string.stickers_nocampaign_desc, res.infoRes)
    }

    @Test
    fun should_show_error_state_when_request_error() {
        // Given
        given(stickersUseCase.getOperations()).willReturn(Single.error(Exception("test")))

        // When
        viewModel = StickersViewModel(
            isHighlightShownUseCase,
            stickersUseCase,
            null,
            tagManager,
        )

        // Then
        val res = viewModel.stickers.value?.firstOrNull() as EmptyStateViewModel

        assertEquals(R.string.error_unexpected, res.titleRes)
        assertEquals(drawable.img_warning_connect, res.imageRes)
    }

    @Test
    fun should_filter_operation_when_specified() {
        // Given
        val operationCode = "OP2"

        given(stickersUseCase.getOperations()).willReturn(
            Single.just(
                listOf(
                    Data.stickersOperation.copy(code = "OP1", title = "OP1"),
                    Data.stickersOperation.copy(code = "OP2", title = "OP2"),
                ),
            ),
        )

        // When
        viewModel =
            StickersViewModel(isHighlightShownUseCase, stickersUseCase, operationCode, tagManager)

        // Then
        val res = viewModel.stickers.value as List<StickersItemViewModel>
        assertEquals(1, res.size)
        assertEquals("OP2", res[0].title)
    }
}
