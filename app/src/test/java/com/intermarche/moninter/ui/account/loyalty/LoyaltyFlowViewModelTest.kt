package com.intermarche.moninter.ui.account.loyalty


import com.google.android.gms.vision.barcode.Barcode
import com.google.common.truth.Truth
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.management.CompleteFormModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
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
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LoyaltyFlowViewModelTest {

    private val mockedAccountService = mock<AccountService>()

    @Mock lateinit var localPreferences: LocalPreferences

    @Mock lateinit var onlinePreferences: OnlinePreferences
    lateinit var userProfile: UserProfile
    val barcodeEmitter = PublishSubject.create<Barcode>()

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: LoyaltyFlowViewModel
    private lateinit var verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase
    private lateinit var form: CompleteFormModel

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        userProfile = IntermarcheUserProfile(localPreferences, onlinePreferences)
        verifyLoyaltyCardUseCase = mock()
        form = CompleteFormModel(null)
        viewModel = LoyaltyFlowViewModel(mockedAccountService,
                                         verifyLoyaltyCardUseCase,
                                         userProfile,
                                         form = form,
                                         barcodeEmitter = barcodeEmitter,
                                         countries = listOf(),
                                         genders = listOf(),
                                         optinValues = listOf(),
                                         shouldResetLoyaltyFlow = true)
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
        given(onlinePreferences.getAccount()).willReturn(fakeOnlineAccount)
        given(onlinePreferences.containsLoyaltyStore()).willReturn(true)
        given(onlinePreferences.getLoyaltyStore()).willReturn(fakeStore)
        val formModel = CompleteFormModel(null)
        val loyaltyStore = viewModel.observeLoyaltyStore().test()

        // When
        val viewModel = LoyaltyFlowViewModel(mockedAccountService, verifyLoyaltyCardUseCase, userProfile, formModel, barcodeEmitter, listOf(country), listOf(gender), emptyList(), false)

        // Then
        assertThat(formModel.lastName, equalTo(fakeOnlineAccount.lastName))
        assertThat(formModel.firstName, equalTo(fakeOnlineAccount.firstName))
        assertThat(formModel.birthDate, equalTo(fakeOnlineAccount.birthDate))
        assertThat(formModel.gender, equalTo(fakeOnlineAccount.gender))
        assertThat(formModel.address, equalTo(fakeOnlineAccount.address!!.address))
        assertThat(formModel.building, equalTo(fakeOnlineAccount.address!!.building))
        assertThat(formModel.sublocality, equalTo(fakeOnlineAccount.address!!.sublocality))
        assertThat(formModel.postCode, equalTo(fakeOnlineAccount.address!!.zipCode))
        assertThat(formModel.city, equalTo(fakeOnlineAccount.address!!.city))
        assertThat(formModel.country, equalTo(fakeOnlineAccount.address!!.country))
        assertThat(formModel.email, equalTo(fakeOnlineAccount.email))
        assertThat(formModel.phone, equalTo(fakeOnlineAccount.cellPhone))

        assertThat(viewModel.getLoyaltyCardNumber(), equalTo(fakeOnlineAccount.loyaltyCard!!.cardNumber))
        assertThat(viewModel.getUserEmail(), equalTo(fakeOnlineAccount.email))
        assertThat(viewModel.userHasCardNumber(), equalTo(true))
        assertThat(viewModel.isLoyaltyPending(), equalTo(false))
        assertThat(viewModel.isAccountMinimal(), equalTo(false))

        loyaltyStore.assertValueCount(1)
                .assertValueAt(0) { it == fakeStore }
    }

    @Test
    fun should_obtain_new_barcode_when_changed() {
        // Given
        val observer = viewModel.observeBarcode().test()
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
        given(onlinePreferences.containsLoyaltyStore()).willReturn(false)
        given(localPreferences.getDriveStore()).willReturn(fakeStore)

        // When
        val loyaltyStore = viewModel.observeLoyaltyStore().test()

        // Then
        loyaltyStore.assertValueCount(1)
                .assertValueAt(0) { it === fakeStore }
        verify(onlinePreferences).saveLoyaltyStore(eq(fakeStore))
    }

    fun should_verify_loyalty_card() {
        // Given
        given(verifyLoyaltyCardUseCase.execute(any())).willReturn(Completable.complete())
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
        Truth.assertThat(quadruplet(viewModel.form))
    }

    @Test(expected = Exception::class)
    fun should_quadruplet_fail_when_form_first_name_is_null() {
        // Given
        form.configure(firstName = null)
        // Then
        Truth.assertThat(quadruplet(viewModel.form))
    }

    @Test(expected = Exception::class)
    fun should_quadruplet_fail_when_form_last_name_is_null() {
        // Given
        form.configure(lastName = null)
        // Then
        Truth.assertThat(quadruplet(viewModel.form))
    }

    @Test(expected = Exception::class)
    fun should_quadruplet_fail_when_form_birth_date_is_null() {
        // Given
        form.configure(birthDate = null)
        // Then
        Truth.assertThat(quadruplet(viewModel.form))
    }
}

private fun CompleteFormModel.configure(loyaltyCardNumber: String? = "1234567890123456789",
                                        firstName: String? = "first name",
                                        lastName: String? = "last name",
                                        birthDate: String? = "11/11/1970") = let {
    this.loyaltyCardNumber = loyaltyCardNumber
    this.firstName = firstName
    this.lastName = lastName
    this.birthDate = birthDate
}

private val country = Account.Country("countryCode", "countryLabel")
private val gender = Account.Gender(0, "gender")

val fakeStore = Store("storeId",
                      "tradeNameLabel",
                      "modelLabel",
                      Store.Contact("tel", "mail", "fax", "mobile"),
                      Store.Address("address", null,
                                    LatLon(0.0, 0.0),
                                    "postCode",
                                    "townLabel",
                                    "region"),
                      listOf(Store.Service("serviceCode", "serviceName")),
                      emptyList(),
                      emptyList(),
                      1)

private val fakeOnlineAccount = Account(
        isPro = false,
        email = "email",
        password = "password",
        address = Account.Address("Address", "zipcode", "city", country, null, null),
        birthDate = "birthdate",
        cellPhone = "cellphone",
        corporation = Account.Corporation("companyName", "siren"),
        firstName = "firstName",
        lastName = "lastName",
        gender = gender,
        isLoyaltyPending = false,
        loyaltyCard = Account.LoyaltyCard("cardNumber", "storeId"),
        optins = Account.Optins(true, true, true, true),
        phone = "phone",
        storeId = "storeId"
)

private val fakeAuthProfile = AuthProfile(accessToken = "accessToken", accountId = "accountId")


