package com.intermarche.moninter.ui.account.loyalty

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LoyaltyLinkViewModelTest {

    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var createLoyaltyCardUseCase: CreateLoyaltyCardUseCase

    @Mock
    private lateinit var updateAccountInformationsUseCase: UpdateAccountInformationsUseCase

    private lateinit var viewModel: LoyaltyLinkingViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
    }

    @Test
    fun should_map_bad_matching_exception() {
        // Given
        viewModel = LoyaltyLinkingViewModel(
            userProfile,
            createLoyaltyCardUseCase,
            updateAccountInformationsUseCase,
        )
        val errorState = viewModel.createMessageFromError(
            LoyaltyException(LoyaltyException.Type.BAD_MATCHING),
        )

        // Then
        assertEquals(
            errorState.title,
            R.string.loyalty_error_dialog_title,
        )
        assertEquals(
            errorState.message,
            R.string.loyalty_error_dialog_user_info_incorrect_link,
        )
    }

    @Test
    fun should_map_canceled_exception() {
        // Given
        viewModel = LoyaltyLinkingViewModel(
            userProfile,
            createLoyaltyCardUseCase,
            updateAccountInformationsUseCase,
        )
        val errorState = viewModel.createMessageFromError(
            LoyaltyException(LoyaltyException.Type.CARD_RESILATED),
        )

        // Then
        assertEquals(
            errorState.title,
            R.string.loyalty_error_dialog_title,
        )
        assertEquals(
            errorState.message,
            R.string.loyalty_error_dialog_card_resiliated,
        )
    }

    @Test
    fun should_map_bad_card_number_exception() {
        // Given
        viewModel = LoyaltyLinkingViewModel(
            userProfile,
            createLoyaltyCardUseCase,
            updateAccountInformationsUseCase,
        )
        val errorState = viewModel.createMessageFromError(
            LoyaltyException(LoyaltyException.Type.CARD_INVALID),
        )

        // Then
        assertEquals(
            errorState.title,
            R.string.loyalty_error_dialog_title,
        )
        assertEquals(
            errorState.message,
            R.string.loyalty_error_dialog_invalid_card,
        )
    }

    @Test
    fun should_map_service_unavailable_exception() {
        // Given
        viewModel = LoyaltyLinkingViewModel(
            userProfile,
            createLoyaltyCardUseCase,
            updateAccountInformationsUseCase,
        )
        val errorState = viewModel.createMessageFromError(
            ServiceUnavailableException(),
        )

        // Then
        assertEquals(
            errorState.title,
            R.string.error_title,
        )
        assertEquals(
            errorState.message,
            R.string.loyalty_error_dialog_verify_msg_unavailable,
        )
    }

    @Test
    fun should_map_generic_exception() {
        // Given
        viewModel = LoyaltyLinkingViewModel(
            userProfile,
            createLoyaltyCardUseCase,
            updateAccountInformationsUseCase,
        )
        val errorState = viewModel.createMessageFromError(
            Exception(),
        )

        // Then
        assertEquals(
            errorState.title,
            R.string.error_title,
        )
        assertEquals(
            errorState.message,
            R.string.loyalty_error_dialog_general_error,
        )
    }
}
