package com.intermarche.moninter.ui.stickers

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.onboarding.Highlights.STICKERS_MANUAL
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.stickers.StickersUseCase
import org.junit.Assert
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
class StickersViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock private lateinit var isHighlightShownUseCase: IsHighlightShownUseCase
    @Mock private lateinit var stickersUseCase: StickersUseCase

    private lateinit var viewModel: StickersViewModel

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)

        viewModel = StickersViewModel(isHighlightShownUseCase, stickersUseCase)
    }

    @Test
    fun should_show_manual_when_first_start() {
        // Given
        given(isHighlightShownUseCase.canShowHighlight(STICKERS_MANUAL)).willReturn(true)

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

}