package com.intermarche.moninter.ui.communities

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.communities.babies.CommunityBabyViewModel
import com.intermarche.moninter.utils.toEpochMilli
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
import org.threeten.bp.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CommunityBabyViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var useCase: CommunityFamilyUseCase

    @Mock
    private lateinit var now: Now

    private lateinit var viewModel: CommunityBabyViewModel

    private val localDate = LocalDate.now()

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(now.localDate()).willReturn(localDate)
    }

    @Test
    fun should_allow_pregnancy_duration() {
        // Given
        given(now.localDate()).willReturn(localDate)
        viewModel = CommunityBabyViewModel(now, useCase)

        // Then
        assertEquals(
            localDate.minusDays(CommunityBabyViewModel.BABY_MIN_AGE_DAYS).toEpochMilli(),
            viewModel.getMaxDateAllowed(),
        )
    }

    @Test
    fun should_allow_born_duration() {
        // Given
        given(now.localDate()).willReturn(localDate)
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.updatePregnancy()

        // Then
        assertEquals(
            localDate.plusMonths(CommunityBabyViewModel.PREGNANCY_DURATION).toEpochMilli(),
            viewModel.getMaxDateAllowed(),
        )
    }

    @Test
    fun should_switch_pregnancy_status() {
        // Given
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.updatePregnancy()

        // Then
        assertTrue(viewModel.editingBaby.value.ongoingPregnancy)
    }

    @Test
    fun should_updateBabyName() {
        val newName = "new_name"
        // Given
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.updateName(newName)

        // Then
        assertEquals(viewModel.editingBaby.value.babyName, newName)
    }

    @Test
    fun should_updateBabyBirthdate() {
        // Given
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.updateBirthDate(1990, 6, 18)

        // Then
        assertEquals(viewModel.editingBaby.value.babyBirthDate, "18/07/1990")
    }

    @Test
    fun should_allow_pregnant_min_date() {
        // Given
        given(now.localDate()).willReturn(localDate)
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.updatePregnancy()

        // Then
        assertEquals(
            localDate.plusDays(CommunityBabyViewModel.BABY_MIN_AGE_DAYS).toEpochMilli(),
            viewModel.getMinDateAllowed(),
        )
    }

    @Test
    fun should_allow_birth_min_date() {
        // Given
        given(now.localDate()).willReturn(localDate)
        viewModel = CommunityBabyViewModel(now, useCase)

        // Then
        assertEquals(
            localDate.minusYears(CommunityBabyViewModel.BABY_MAX_AGE_YEARS).toEpochMilli(),
            viewModel.getMinDateAllowed(),
        )
    }

    @Test
    fun should_not_return_error_when_no_name_and_pregnant() {
        // Given
        given(now.localDate()).willReturn(localDate)
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.updatePregnancy()
        viewModel.hasErrors()

        // Then
        assertFalse(viewModel.editingBaby.value.nameError)
    }

    @Test
    fun should_return_error_when_no_name() {
        // Given
        given(now.localDate()).willReturn(localDate)
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.hasErrors()

        // Then
        assertTrue(viewModel.editingBaby.value.nameError)
    }

    @Test
    fun should_not_return_error_when_has_name() {
        // Given
        given(now.localDate()).willReturn(localDate)
        viewModel = CommunityBabyViewModel(now, useCase)

        // When
        viewModel.updateName("name")
        viewModel.hasErrors()

        // Then
        assertFalse(viewModel.editingBaby.value.nameError)
    }
}
