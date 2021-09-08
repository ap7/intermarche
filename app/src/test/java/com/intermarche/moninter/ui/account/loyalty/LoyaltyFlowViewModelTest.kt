package com.intermarche.moninter.ui.account.loyalty


import android.content.SharedPreferences
import android.os.Build
import com.google.android.gms.vision.barcode.Barcode
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.TosData
import com.intermarche.moninter.domain.auth.AuthProfile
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
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.subjects.PublishSubject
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

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LoyaltyFlowViewModelTest {

    private val mockedAccountService = mock<AccountService>()

    @Mock
    lateinit var localPreferences: LocalPreferences

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences
    @Mock private lateinit var termsOfServiceApi: TermsOfServiceApi
    @Mock private lateinit var storesManager: UserStoresManager
    private lateinit var userProfile: UserProfile
    private val barcodeEmitter = PublishSubject.create<Barcode>()

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: LoyaltyFlowViewModel
    private lateinit var barcodeViewModel: BarCodeViewModeSearch
    private lateinit var verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase
    private lateinit var form: FullFormModel
    private lateinit var loyaltyRepository: LoyaltyRepository
    @Mock private lateinit var mockPreferences: SharedPreferences


    private val account = onlineAccount

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPreferences)
        userProfile = IntermarcheUserProfile(localPreferences, onlinePreferences)
        barcodeViewModel = BarCodeViewModeSearch(barcodeEmitter, mock(), mock(), mock(), mock(),mock(), mock())
        verifyLoyaltyCardUseCase = mock()
        form = FullFormModel(null, listOf(), listOf())
        loyaltyRepository = mock()
        given(userProfile.getAccount()).willReturn(account)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        viewModel = LoyaltyFlowViewModel(mockedAccountService,
                                         verifyLoyaltyCardUseCase,
                                         userProfile,
                                         termsOfServiceApi, UrlEnvConfig.QA,
                                         form = form,
                                         storesManager = storesManager,
                                         shouldResetLoyaltyFlow = true,
                                         loyaltyRepository = loyaltyRepository,
                                         localPreferences = localPreferences)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
    }

    @Test
    fun should_complete_when_no_errors() {
        given(mockedAccountService.updateAccount(any(), any())).willReturn(Completable.complete())
        val observer = TestObserver<Unit>()
        viewModel.updateAccountWithLoyaltyInfo().subscribe(observer)
        observer.assertComplete()
    }

    @Test
    fun should_handle_unexpected_error() {
        given(mockedAccountService.updateAccount(any(), any())).willReturn(Completable.error(Exception()))
        val observer = TestObserver<Unit>()
        viewModel.updateAccountWithLoyaltyInfo().subscribe(observer)
        observer.assertError(Exception::class.java)
        observer.assertErrorMessage(null)
    }

    @Test
    fun should_fill_complete_form_and_map_user_info_when_user_profile_exists() {
        // Given
        given(onlinePreferences.getAccount()).willReturn(onlineAccount)
        given(onlinePreferences.getLoyaltyStore()).willReturn(store)
        val formModel = FullFormModel(null, listOf(), listOf())
        val loyaltyStore = viewModel.observeLoyaltyStore().test()

        // When
        val viewModel = LoyaltyFlowViewModel(mockedAccountService, verifyLoyaltyCardUseCase, userProfile, termsOfServiceApi,
                                             UrlEnvConfig.QA, formModel, storesManager, false, loyaltyRepository, localPreferences)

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
    fun should_obtain_new_barcode_when_changed() {
        // Given
        val observer = barcodeViewModel.observeBarcode().test()
        val barcode = Barcode()

        // When
        barcodeEmitter.onNext(barcode)

        // Then
        observer.assertValueCount(1)
                .assertValueAt(0) { it === barcode }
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
        given(verifyLoyaltyCardUseCase.execute(any())).willReturn(Single.just(LoyaltyState(null, OK)))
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
    fun should_not_update_information_when_it_is_same_as_account_data() {
        // Given
        // -> barCodeviewModel is initialized with account data
        given(mockedAccountService.updateAccount(any(), any())).willReturn(Completable.complete())
         viewModel.form.loyaltyCardNumber = "cardNumber"
        viewModel.flowType = LINKING(false)

        // When
        val test = viewModel.updateAccountWithLoyaltyInfo().test()

        // Then
        test.assertComplete()
        verify(mockedAccountService).updateAccount(eq("accountId"), argThat {
            it.firstName == null && it.lastName == null && it.birthDate == null && it.phone == null
                    && it.loyaltyCardNumber == "cardNumber" && it.isCreatingLoyaltyCard == false && it.listOfTos == emptyList<TosData>() && it.activeCard == null && it.attachLSCard == null
        })
    }
}

private fun FullFormModel.configure(loyaltyCardNumber: String? = "1234567890123456789",
                                    firstName: String? = "first name",
                                    lastName: String? = "last name",
                                    birthDate: LocalDate? = LocalDate.of(11, 11, 1970)) = let {
    this.loyaltyCardNumber = loyaltyCardNumber
    this.firstName = firstName
    this.lastName = lastName
    this.birthDate = birthDate
}
