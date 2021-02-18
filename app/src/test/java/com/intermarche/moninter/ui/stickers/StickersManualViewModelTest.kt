package com.intermarche.moninter.ui.stickers

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.HEADER
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.HEADER_TITLE
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.PARAGRAPH
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.domain.onboarding.Highlights.STICKERS_MANUAL
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.management.AccountConnectedViewModel
import com.intermarche.moninter.utils.capture
import io.reactivex.Single
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config


@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class StickersManualViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock private lateinit var parentViewModel: StickersViewModel
    @Mock private lateinit var isHighlightShownUseCase: IsHighlightShownUseCase
    @Mock private lateinit var stickersUseCase: StickersUseCase

//    @Mock lateinit var sharedPreferences: SharedPreferences

    private lateinit var viewModel: StickersManualViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(stickersUseCase.getManualContent()).willReturn(Single.just(emptyList()))
    }

    @Test
    fun should_have_layout_specificities_when_onboarding() {
        // When
        val viewModel1 = StickersManualViewModel(parentViewModel, isHighlightShownUseCase, stickersUseCase, false)
        val viewModel2 = StickersManualViewModel(parentViewModel, isHighlightShownUseCase, stickersUseCase, true)

        //Then
        assertEquals(R.string.stickers_manual_title2, viewModel1.title)
        assertEquals(R.drawable.ic_close, viewModel1.actionIcon)


        // onboarding
        assertEquals(R.string.stickers_manual_title, viewModel2.title)
        assertEquals(R.drawable.ic_arrow_back, viewModel2.actionIcon)
    }

    @Test
    fun should_close_parent_when_onboarding_and_onClickclose() {
        // Given
        val viewModel = StickersManualViewModel(parentViewModel, isHighlightShownUseCase, stickersUseCase, true)

        // When
        viewModel.onClickClose()

        // Then
        Mockito.verify(parentViewModel).onClickBack()
    }


    @Test
    fun should_set_seen_when_clickok() {
        // Given
        val viewModel = StickersManualViewModel(parentViewModel, isHighlightShownUseCase, stickersUseCase, true)

        // When
        viewModel.onClickOk(null)

        // Then
        val arg: ArgumentCaptor<Highlights> = ArgumentCaptor.forClass(Highlights::class.java)

        Mockito.verify(isHighlightShownUseCase).hasSeenHighlight(capture(arg))
        assertEquals(STICKERS_MANUAL, arg.value)
    }

    @Test
    fun should_fill_view_with_manual_content() {
        // Given
        given(stickersUseCase.getManualContent()).willReturn(Single.just(listOf(
                Data.mobileLandingItem.copy(type = HEADER_TITLE, value = "titre"),
                Data.mobileLandingItem.copy(type = PARAGRAPH, value = "paragraph1"),
                Data.mobileLandingItem.copy(type = HEADER, value = "header1")
                )))

        // When
        viewModel = StickersManualViewModel(parentViewModel, isHighlightShownUseCase, stickersUseCase, false)

        // Then
        assertEquals("titre", viewModel.headerTitle.get())
        assertTrue(viewModel.sections.get(0) is StickersManualParagraphViewModel)
        assertEquals("paragraph1", (viewModel.sections.get(0) as StickersManualParagraphViewModel).text)

        assertTrue(viewModel.sections.get(1) is StickersManualHeaderViewModel)
        assertEquals("header1", (viewModel.sections.get(1) as StickersManualHeaderViewModel).text)
    }

}