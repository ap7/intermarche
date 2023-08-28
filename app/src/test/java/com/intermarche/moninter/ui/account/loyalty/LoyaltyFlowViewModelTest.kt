package com.intermarche.moninter.ui.account.loyalty

import android.content.SharedPreferences
import android.os.Build
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.BarCodeViewModeSearch
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.hamcrest.CoreMatchers.equalTo
import org.junit.Assert.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LoyaltyFlowViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val mockedAccountService = mock<AccountService>()

    @Mock
    lateinit var localPreferences: LocalPreferences

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences

    @Mock
    private lateinit var termsOfServiceApi: TermsOfServiceApi

    @Mock
    private lateinit var storesManager: UserStoresManager
    private lateinit var userProfile: UserProfile

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: LoyaltyFlowViewModel
    private lateinit var barcodeViewModel: BarCodeViewModeSearch
    private lateinit var verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase

    @Mock
    private lateinit var createLoyaltyCardUseCase: CreateLoyaltyCardUseCase
    private lateinit var form: FullFormModel
    private lateinit var loyaltyRepository: LoyaltyRepository

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    @Mock
    private lateinit var updateAccountInformationsUseCase: UpdateAccountInformationsUseCase

    private val account = onlineAccount

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPreferences)
        userProfile = IntermarcheUserProfile(localPreferences, onlinePreferences)
        barcodeViewModel =
            BarCodeViewModeSearch(mock(), mock(), mock(), mock())
        verifyLoyaltyCardUseCase = mock()
        form = FullFormModel(
            "FRA",
            listOf(Account.Country("FRA", "France Métropolitaine et Corse")),
            listOf(), tagManager = mock(),
        )
        loyaltyRepository = mock()
        given(userProfile.getAccount()).willReturn(account)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        viewModel = LoyaltyFlowViewModel(
            mockedAccountService,
            verifyLoyaltyCardUseCase,
            createLoyaltyCardUseCase,
            userProfile,
            termsOfServiceApi, UrlEnvConfig.QA,
            form = form,
            storesManager = storesManager,
            loyaltyRepository = loyaltyRepository,
            updateAccountInformationsUseCase = updateAccountInformationsUseCase,
            backgroundDispatcher = testDispatcher,
        )
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accountId"))
    }

    @Test
    fun should_fill_complete_form_and_map_user_info_when_user_profile_exists() {
        // Given
        given(onlinePreferences.getAccount()).willReturn(onlineAccount)
        given(onlinePreferences.getLoyaltyStore()).willReturn(store)
        val formModel = FullFormModel(
            "FRA",
            listOf(Account.Country("FRA", "France Métropolitaine et Corse")),
            listOf(Account.Gender(0, "gender")),
            tagManager = mock(),
        )
        val loyaltyStore = viewModel.observeLoyaltyStore().test()

        // When
        val viewModel = LoyaltyFlowViewModel(
            mockedAccountService, verifyLoyaltyCardUseCase, createLoyaltyCardUseCase,
            userProfile, termsOfServiceApi, UrlEnvConfig.QA, formModel, storesManager,
            loyaltyRepository, updateAccountInformationsUseCase,
        )

        // Then
        assertThat(formModel.lastName, equalTo(onlineAccount.lastName))
        assertThat(formModel.firstName, equalTo(onlineAccount.firstName))
        assertThat(formModel.birthDate, equalTo(onlineAccount.birthDate))
        assertThat(formModel.gender, equalTo(onlineAccount.gender))
        assertThat(formModel.address, equalTo(onlineAccount.address!!.address))
        assertThat(formModel.building, equalTo(onlineAccount.address!!.building))
        assertThat(formModel.sublocality, equalTo(onlineAccount.address!!.sublocality))
        assertThat(formModel.postCode, equalTo(onlineAccount.address!!.zipCode))
        assertThat(formModel.city, equalTo(onlineAccount.address!!.city))
        assertThat(formModel.country, equalTo(onlineAccount.address!!.country))
        assertThat(formModel.email, equalTo(onlineAccount.email))
        assertThat(formModel.phone, equalTo(onlineAccount.cellPhone))

        assertThat(viewModel.getUserEmail(), equalTo(onlineAccount.email))
        assertThat(viewModel.userHasCardNumber(), equalTo(true))
        assertThat(viewModel.isLoyaltyPending(), equalTo(false))
        assertThat(viewModel.isAccountMinimal(), equalTo(false))

        loyaltyStore.assertValueCount(1)
            .assertValueAt(0) { it == store }
    }

    @Test
    fun should_save_drive_store_as_loyalty_store_when_no_loyalty_store() {
        // Given
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))

        // When
        val loyaltyStore = viewModel.observeLoyaltyStore().test()

        // Then
        loyaltyStore.assertValueCount(1)
            .assertValueAt(0) { it === store }
        verify(onlinePreferences).saveLoyaltyStore(eq(store))
    }

    fun should_verify_loyalty_card() {
        // Given
        given(verifyLoyaltyCardUseCase.execute(any())).willReturn(
            Single.just(
                LoyaltyState(
                    null,
                    OK,
                ),
            ),
        )
        form.configure()
        // Then
        viewModel.verifyLoyaltyCard()
            .test()
            .assertNoErrors()
            .assertComplete()
    }

    @Test(expected = Exception::class)
    fun should_quadruplet_fail_when_form_card_number_is_null() {
        // Given
        form.configure(loyaltyCardNumber = null)
        // Then
        Truth.assertThat(formToQuadruplet(viewModel.form))
    }

    @Test(expected = Exception::class)
    fun should_quadruplet_fail_when_form_first_name_is_null() {
        // Given
        form.configure(firstName = null)
        // Then
        Truth.assertThat(formToQuadruplet(viewModel.form))
    }

    @Test(expected = Exception::class)
    fun should_quadruplet_fail_when_form_last_name_is_null() {
        // Given
        form.configure(lastName = null)
        // Then
        Truth.assertThat(formToQuadruplet(viewModel.form))
    }

    @Test(expected = Exception::class)
    fun should_quadruplet_fail_when_form_birth_date_is_null() {
        // Given
        form.configure(birthDate = null)
        // Then
        Truth.assertThat(formToQuadruplet(viewModel.form))
    }

    @Test
    fun should_attach_loyalty_card() = runTest(testDispatcher) {
        // Given
        viewModel.form.loyaltyCardNumber = "cardNumber"
        viewModel.tosCode = "code"
        viewModel.tosVersion = "version"
        given(createLoyaltyCardUseCase.attachLoyaltyCard(any(), any()))
            .willReturn(Result.success(Unit))
        viewModel.flowType = LINKING(false)

        // When
        viewModel.submitRequest()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            verify(createLoyaltyCardUseCase).attachLoyaltyCard(
                eq("cardNumber"),
                argThat {
                    it.first().code == "code" &&
                        it.first().version == "version"
                },
            )
            val res = awaitItem()
            Truth.assertThat(res).isInstanceOf(SingleEvent.AttachCardSuccess::class.java)
        }
    }

    @Test
    fun should_create_card() = runTest(testDispatcher) {
        // Given
        viewModel.tosCode = "code"
        viewModel.tosVersion = "version"
        given(createLoyaltyCardUseCase.createLoyaltyCard(any()))
            .willReturn(Result.success(Unit))
        viewModel.flowType = LoyaltyFlowViewModel.FlowType.CREATION(false)

        // When
        viewModel.submitRequest()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            verify(createLoyaltyCardUseCase).createLoyaltyCard(
                argThat {
                    it.first().code == "code" &&
                        it.first().version == "version"
                },
            )
            val res = awaitItem()
            Truth.assertThat(res).isInstanceOf(SingleEvent.CreateCardSuccess::class.java)
        }
    }

    @Test
    fun should_create_card_with_account() = runTest(testDispatcher) {
        // Given
        given(mockedAccountService.createAccount(any(), any()))
            .willReturn(Result.success(Unit))
        viewModel.flowType = LoyaltyFlowViewModel.FlowType.CREATION(true)

        // When
        viewModel.submitRequest()

        // Then
        viewModel.singleEvent.test {
            advanceUntilIdle()
            verify(mockedAccountService).createAccount(
                argThat {
                    it.isCreatingLoyaltyCard == true
                },
                any(),
            )
            val res = awaitItem()
            Truth.assertThat(res).isInstanceOf(SingleEvent.CreateAccountWithCardSuccess::class.java)
        }
    }
}

private fun FullFormModel.configure(
    loyaltyCardNumber: String? = "1234567890123456789",
    firstName: String? = "first name",
    lastName: String? = "last name",
    birthDate: LocalDate? = LocalDate.of(11, 11, 1970),
) = let {
    this.loyaltyCardNumber = loyaltyCardNumber
    this.firstName = firstName
    this.lastName = lastName
    this.birthDate = birthDate
}
