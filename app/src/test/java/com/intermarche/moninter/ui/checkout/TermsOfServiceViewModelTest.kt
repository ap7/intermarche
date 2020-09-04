package com.intermarche.moninter.ui.checkout

import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.system.AndroidResources
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class TermsOfServiceViewModelTest {

    @Mock private lateinit var userProfile: UserProfile

    private lateinit var viewModel: TermsOfServiceViewModel
    private lateinit var resources: AndroidResources

    @Before
    fun setUp() {
        MockitoAnnotations.initMocks(this)
        resources = AndroidResources(RuntimeEnvironment.application)
        viewModel = TermsOfServiceViewModel(userProfile, null, resources)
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
