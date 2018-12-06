package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.domain.UserProfile
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class TermsOfServiceViewModelTest {

    @Mock private lateinit var userProfile: UserProfile

    private lateinit var viewModel: TermsOfServiceViewModel

    @Before
    fun setUp() {
        viewModel = TermsOfServiceViewModel(userProfile, null)
    }

    @Test
    fun should_validate_terms_of_service_when_checked() {
        // given
        viewModel.isTosChecked.set(true)

        // when
        val isValid = viewModel.validateTos()

        // then
        Assert.assertTrue(isValid)
        Assert.assertFalse(viewModel.hasTosError.get())
    }

    @Test
    fun should_not_validate_terms_of_service_when_unchecked() {
        // given
        viewModel.isTosChecked.set(false)

        // when
        val isValid = viewModel.validateTos()

        // then
        Assert.assertFalse(isValid)
        Assert.assertTrue(viewModel.hasTosError.get())
    }
}
