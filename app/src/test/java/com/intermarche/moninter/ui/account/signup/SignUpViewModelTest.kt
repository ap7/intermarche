package com.intermarche.moninter.ui.account.signup

import android.content.SharedPreferences
import app.cash.turbine.test
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateSocialAccountUseCase
import com.intermarche.moninter.domain.account.signup.EmailAlreadyExistException
import com.intermarche.moninter.domain.account.signup.FieldValidationException
import com.intermarche.moninter.domain.account.signup.InactiveAccountException
import com.intermarche.moninter.domain.account.signup.UnexpectedAccountException
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.account.signup.legacy.FullFormModel
import com.intermarche.moninter.ui.account.signup.legacy.SignUpViewModel
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyChoiceState
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class SignUpViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)
    private val mockedAccountService = mock<AccountService>()
    private val updateSocialAccountUseCase = mock<UpdateSocialAccountUseCase>()
    private val createLoyaltyCardUseCase = mock<CreateLoyaltyCardUseCase>()

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    @Mock
    private lateinit var storesManager: UserStoresManager

    private lateinit var viewModel: SignUpViewModel
    private val email = "email@y.com"

    @Before
    fun before() {
        FeatureFlippingLocal.init(sharedPreferences)
        viewModel = SignUpViewModel(
            mockedAccountService,
            storesManager,
            FullFormModel(
                "FRA",
                listOf(Account.Country("FRA", "France")),
                listOf(),
                tagManager = mock(),
            ),
            mock(),
            updateSocialAccountUseCase = updateSocialAccountUseCase,
            onlinePreferences = mock(),
            cartsSyncerUseCase = mock(),
            backgroundDispatcher = testDispatcher,
            createLoyaltyCardUseCase = createLoyaltyCardUseCase,
            tagManager = mock(),
            captchaKey = "",
        )
        viewModel.form.email = email
        BDDMockito.given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getLoyaltyInAccountCreationId()),
                any(),
            ),
        ).willReturn(true)
    }

    private val tokenRecapatcha = "test captacha"

    @Test
    fun should_complete_when_no_errors() = runTest(testDispatcher) {
        given(
            mockedAccountService.validateCredentials(
                eq(email),
                ArgumentMatchers.isNull(),
                eq(tokenRecapatcha),
            ),
        ).willReturn(
            Result.success(Unit),
        )
        viewModel.validateCredentials(tokenRecapatcha)
        viewModel.singleEvent.test {
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.EmailValidationSuccess)
        }
    }

    @Test
    fun should_fail_if_email_already_exists() = runTest(testDispatcher) {
        given(
            mockedAccountService.validateCredentials(
                eq(email),
                ArgumentMatchers.isNull(),
                eq(tokenRecapatcha),
            ),
        ).willReturn(
            Result.failure(FieldValidationException(code = "EMAIL_ALREADY_USED")),
        )
        viewModel.validateCredentials(tokenRecapatcha)
        viewModel.singleEvent.test {
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.EmailValidationError)
            Assert.assertTrue(
                (item as? SignUpViewModel.SingleEvent.EmailValidationError)?.throwable
                is EmailAlreadyExistException,
            )
        }
    }

    @Test
    @Suppress("MaxLineLength")
    fun should_fail_if_account_is_inactive() = runTest(testDispatcher) {
        given(
            mockedAccountService.validateCredentials(
                eq(email),
                ArgumentMatchers.isNull(),
                eq(tokenRecapatcha),
            ),
        ).willReturn(
            Result.failure(FieldValidationException(code = "erreur.compte.inactif")),
        )
        viewModel.validateCredentials(tokenRecapatcha)
        viewModel.singleEvent.test {
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.EmailValidationError)
            Assert.assertTrue(
                (item as? SignUpViewModel.SingleEvent.EmailValidationError)?.throwable
                is InactiveAccountException,
            )
        }
    }

    @Test
    fun should_handle_unexpected_error() = runTest(testDispatcher) {
        given(
            mockedAccountService.validateCredentials(
                eq(email),
                ArgumentMatchers.isNull(),
                eq(tokenRecapatcha),
            ),
        ).willReturn(
            Result.failure(Exception()),
        )

        viewModel.validateCredentials(tokenRecapatcha)
        viewModel.singleEvent.test {
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.EmailValidationError)
            Assert.assertTrue(
                (item as? SignUpViewModel.SingleEvent.EmailValidationError)?.throwable
                is UnexpectedAccountException,
            )
        }
    }

    @Test
    fun should_observe_nothing_when_no_store_selected() {
        // Given
        given(storesManager.getStoreOrError()).willReturn(
            Single.error(
                StoreStatusException(
                    UserShouldChoose,
                ),
            ),
        )

        // When
        val storeObserver = viewModel.observePreferredStore().test()

        // Then
        storeObserver.assertNoValues()
            .assertNoErrors()
            .assertComplete()
    }

    @Test
    fun should_get_user_store_when_store_is_selected() {
        // Given
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))

        // When
        val storeObserver = viewModel.observePreferredStore().test()

        // Then
        storeObserver.assertValueCount(1)
            .assertValueAt(0) { it == store }
            .assertNoErrors()
            .assertComplete()
    }

    @Test
    fun should_create_account_with_card_creation_when_account_complete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = false
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.CardCreationOption(
                isError = false,
                isCGUAccepted = true,
                isChecked = true,
            ),
        )
        given(mockedAccountService.createAccount(any(), any())).willReturn(Result.success(Unit))

        // When
        viewModel.submitAccountCreation(tokenRecapatcha)

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.AccountCreationSuccess)
            verify(mockedAccountService, once()).createAccount(
                argThat {
                    it.isCreatingLoyaltyCard == true && it.loyaltyCardNumber == null
                },
                argThat {
                    it == tokenRecapatcha
                },
            )
        }
    }

    @Test
    fun should_create_account_with_card_linking_when_account_complete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = false
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.AttachCardOption(
                isError = false,
                cardNumber = "cardNumber",
                isChecked = true,
            ),
        )
        given(mockedAccountService.createAccount(any(), any())).willReturn(Result.success(Unit))

        // When
        viewModel.submitAccountCreation(tokenRecapatcha)

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.AccountCreationSuccess)
            verify(mockedAccountService, once()).createAccount(
                argThat {
                    it.isCreatingLoyaltyCard == null && it.loyaltyCardNumber == "cardNumber"
                },
                argThat {
                    it == tokenRecapatcha
                },
            )
        }
    }

    @Test
    fun should_fail_create_account_when_account_complete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = false
        given(mockedAccountService.createAccount(any(), any()))
            .willReturn(Result.failure(Throwable()))

        // When
        viewModel.submitAccountCreation(tokenRecapatcha)

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.AccountCreationFailure)
        }
    }

    @Test
    fun should_complete_social_account_when_account_Incomplete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = true
        given(updateSocialAccountUseCase.execute(any())).willReturn(Result.success(Unit))

        // When
        viewModel.onValidateFormCLick()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.SocialLoginFinalisationSuccess)
        }
    }

    @Test
    fun should_fail_complete_social_account_when_account_Incomplete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = true
        given(updateSocialAccountUseCase.execute(any())).willReturn(Result.failure(Throwable()))

        // When
        viewModel.onValidateFormCLick()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.SocialLoginFinalisationFailure)
        }
    }

    @Test
    fun should_complete_social_account_and_then_create_card_when_account_Incomplete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = true
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.CardCreationOption(
                isError = false,
                isCGUAccepted = true,
                isChecked = true,
            ),
        )
        given(updateSocialAccountUseCase.execute(any())).willReturn(Result.success(Unit))
        given(createLoyaltyCardUseCase.createLoyaltyCard(any())).willReturn(Result.success(Unit))

        // When
        viewModel.onValidateFormCLick()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.SocialLoginFinalisationSuccess)
            verify(createLoyaltyCardUseCase, once()).createLoyaltyCard(any())
        }
    }

    @Test
    fun should_complete_social_account_and_then_fail_create_card_when_account_Incomplete() =
        runTest {
            // Given
            viewModel.form.isPro = false
            viewModel.isSocialAccountCompletion = true
            viewModel.updateLoyaltyChoice(
                UiLoyaltyChoiceState.CardCreationOption(
                    isError = false,
                    isCGUAccepted = true,
                    isChecked = true,
                ),
            )
            given(updateSocialAccountUseCase.execute(any())).willReturn(Result.success(Unit))
            given(createLoyaltyCardUseCase.createLoyaltyCard(any())).willReturn(
                Result.failure(
                    Throwable(),
                ),
            )

            // When
            viewModel.onValidateFormCLick()

            // Then
            viewModel.singleEvent.test {
                advanceUntilIdle()
                val item = awaitItem()
                Assert.assertTrue(
                    item is SignUpViewModel.SingleEvent.SocialLoginCardCreationFailure,
                )
                verify(createLoyaltyCardUseCase, once()).createLoyaltyCard(any())
            }
        }

    @Test
    fun should_complete_social_account_and_then_link_card_when_account_Incomplete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = true
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.AttachCardOption(
                isError = false,
                isChecked = true,
                cardNumber = "cardNumber",
            ),
        )
        given(updateSocialAccountUseCase.execute(any())).willReturn(Result.success(Unit))
        given(createLoyaltyCardUseCase.attachLoyaltyCard(any(), any()))
            .willReturn(Result.success(Unit))

        // When
        viewModel.onValidateFormCLick()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.SocialLoginFinalisationSuccess)
            verify(createLoyaltyCardUseCase, once()).attachLoyaltyCard(
                eq("cardNumber"),
                any(),
            )
        }
    }

    @Test
    fun should_complete_social_account_and_then_fail_link_card_when_account_Incomplete() = runTest {
        // Given
        viewModel.form.isPro = false
        viewModel.isSocialAccountCompletion = true
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.AttachCardOption(
                isError = false,
                isChecked = true,
                cardNumber = "cardNumber",
            ),
        )
        given(updateSocialAccountUseCase.execute(any())).willReturn(Result.success(Unit))
        given(createLoyaltyCardUseCase.attachLoyaltyCard(any(), any()))
            .willReturn(Result.failure(Throwable()))

        // When
        viewModel.onValidateFormCLick()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            Assert.assertTrue(item is SignUpViewModel.SingleEvent.SocialLoginCardLinkingFailure)
            verify(createLoyaltyCardUseCase, once()).attachLoyaltyCard(
                eq("cardNumber"),
                any(),
            )
        }
    }

    @Test
    fun should_return_true_when_loyalty_section_is_valid() {
        // Given
        viewModel.form.isPro = false
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.AttachCardOption(
                isError = false,
                isChecked = true,
                cardNumber = "cardNumber",
                isCGUAccepted = true,
            ),
        )

        // When
        val res = viewModel.isLoyaltySectionValid()

        // Then
        Assert.assertTrue(res)
    }

    @Test
    fun should_return_false_when_tos_section_is_invalid() {
        // Given
        viewModel.form.isPro = false
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.AttachCardOption(
                isError = false,
                isChecked = true,
                cardNumber = "cardNumber",
                isCGUAccepted = false,
            ),
        )

        // When
        val res = viewModel.isLoyaltySectionValid()

        // Then
        Assert.assertTrue(res)
    }

    @Test
    fun should_return_false_when_loyalty_section_is_not_valid() {
        // Given
        viewModel.form.isPro = false
        viewModel.updateLoyaltyChoice(
            UiLoyaltyChoiceState.AttachCardOption(
                isError = true,
                isChecked = true,
                cardNumber = "cardNumber",
            ),
        )

        // When
        val res = viewModel.isLoyaltySectionValid()

        // Then
        Assert.assertFalse(res)
    }

    @Test
    fun should_return_true_when_loyalty_section_not_enabled_FF_case() {
        // Given
        BDDMockito.given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getLoyaltyInAccountCreationId()),
                any(),
            ),
        ).willReturn(false)

        // When
        val res = viewModel.isLoyaltySectionValid()

        // Then
        Assert.assertTrue(res)
    }

    @Test
    fun should_return_true_when_loyalty_section_not_enabled_pro_form_case() {
        // Given
        viewModel.form.isPro = true

        // When
        val res = viewModel.isLoyaltySectionValid()

        // Then
        Assert.assertTrue(res)
    }
}
