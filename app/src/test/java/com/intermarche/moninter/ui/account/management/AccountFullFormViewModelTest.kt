package com.intermarche.moninter.ui.account.management

import android.content.SharedPreferences
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.accountFixture
import com.intermarche.moninter.domain.account.address.UpdateUserBillingAddressUseCase
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.signup.legacy.FullFormModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.isNull
import org.mockito.kotlin.willReturn

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class AccountFullFormViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private val mockPreferences = mock<SharedPreferences>()

    @Mock
    private lateinit var updateAccountInformationsUseCase: UpdateAccountInformationsUseCase

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var updateUserBillingAddressUseCase: UpdateUserBillingAddressUseCase

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: AccountCompletionViewModel
    private lateinit var form: FullFormModel

    @Before
    fun before() {
        FeatureFlippingLocal.init(mockPreferences)
        form = FullFormModel(
            "FRA",
            listOf(Account.Country("FRA", "France")),
            listOf(),
            tagManager = mock(),
        )
        given(
            mockPreferences.getBoolean(
                eq(FeatureFlippingConfig.getOptinPostalAddressId()),
                any(),
            ),
        ).willReturn { true }
        viewModel = AccountCompletionViewModel(
            updateUserBillingAddressUseCase = updateUserBillingAddressUseCase,
            updateAccountInformationsUseCase = updateAccountInformationsUseCase,
            userProfile = userProfile,
            form = form,
            backgroundDispatcher = testDispatcher,
        )
    }

    @Test
    fun should_complete_when_no_errors() = runTest(testDispatcher) {
        // Given
        form.firstName = "firstName"
        given(userProfile.getAccount()).willReturn(
            accountFixture.copy(
                address = null,
                firstName = null,
            ),
        )
        given(updateAccountInformationsUseCase.execute(any())).willReturn(
            Result.success(
                Unit,
            ),
        )

        // When
        viewModel.submitForm()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val result = awaitItem()
            Truth.assertThat(result).isInstanceOf(
                AccountCompletionViewModel.SingleEvent.FinishWithSuccess::class.java,
            )
        }
    }

    @Test
    fun should_handle_unexpected_error() = runTest(testDispatcher) {
        // Given
        form.firstName = "firstName"
        given(userProfile.getAccount()).willReturn(
            accountFixture.copy(
                address = null,
                firstName = null,
            ),
        )
        given(updateAccountInformationsUseCase.execute(any())).willReturn(
            Result.failure(
                Exception(),
            ),
        )

        // When
        viewModel.submitForm()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val result = awaitItem()
            Truth.assertThat(result).isInstanceOf(
                AccountCompletionViewModel.SingleEvent.AccountCreationFailure::class.java,
            )
        }
    }

    @Test
    fun should_create_billing_address() = runTest(testDispatcher) {
        // Given
        form.address = accountFixture.address?.address
        form.city = accountFixture.address?.city
        form.postCode = accountFixture.address?.zipCode
        form.country = accountFixture.address?.country
        given(userProfile.getAccount()).willReturn(accountFixture.copy(address = null))
        given(
            updateUserBillingAddressUseCase.execute(
                id = eq(UserAddress.ID_ADDRESS_IN_CREATION),
                mainAddress = eq(form.address ?: ""),
                building = isNull(),
                cityName = eq(form.city ?: ""),
                country = eq(form.country ?: Account.Country("", "")),
                postCode = eq(form.postCode ?: ""),
                postBox = isNull(),
            ),
        ).willReturn(
            Result.success(Unit),
        )

        // When
        viewModel.submitForm()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val result = awaitItem()
            Truth.assertThat(result).isInstanceOf(
                AccountCompletionViewModel.SingleEvent.CreateBillingAddressSuccess::class.java,
            )
        }
    }

    @Test
    fun should_Fail_creating_billing_address() = runTest(testDispatcher) {
        // Given
        form.address = accountFixture.address?.address
        form.city = accountFixture.address?.city
        form.postCode = accountFixture.address?.zipCode
        form.country = accountFixture.address?.country
        given(userProfile.getAccount()).willReturn(accountFixture.copy(address = null))
        given(
            updateUserBillingAddressUseCase.execute(
                id = eq(UserAddress.ID_ADDRESS_IN_CREATION),
                mainAddress = eq(form.address ?: ""),
                building = isNull(),
                cityName = eq(form.city ?: ""),
                country = eq(form.country ?: Account.Country("", "")),
                postCode = eq(form.postCode ?: ""),
                postBox = isNull(),
            ),
        ).willReturn(
            Result.failure(Throwable()),
        )

        // When
        viewModel.submitForm()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val result = awaitItem()
            Truth.assertThat(result).isInstanceOf(
                AccountCompletionViewModel.SingleEvent.CreateBillingAddressFailure::class.java,
            )
        }
    }
}
