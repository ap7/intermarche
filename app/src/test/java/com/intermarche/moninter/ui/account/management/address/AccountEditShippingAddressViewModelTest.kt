package com.intermarche.moninter.ui.account.management.address

import android.os.Build
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.checkout.shipping.Data.fullAddress
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.ControlledLengthField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.isNull
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment.getApplication
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AccountEditShippingAddressViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var formValidator: FormValidator

    @Mock
    private lateinit var upsertShippingAddressInteractor: UpsertShippingAddressInteractor

    @Mock
    private lateinit var userAddressesRepository: UserAddressesRepository

    @Mock
    private lateinit var editShippingAddressUseCase: EditShippingAddressUseCase

    private val countries = listOf(
        Country("FRA", "France"),
        Country("GER", "Deutschland"),
        Country("UK", "England"),
    )

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        ItmSchedulers.initForTests()
        given(userAddressesRepository.getCityNamesForZipcode(any())).willReturn(
            Single.error(
                RuntimeException("Not your business !"),
            ),
        )
    }

    @Test
    fun should_trigger_form_validation_when_validate() = runTest(testDispatcher) {
        // Given
        val initialAddress = fullAddress
        val viewModel = createViewModel(initialAddress)
        given(formValidator.validateForm()).willReturn(true)
        given(upsertShippingAddressInteractor.execute(any(), any(), any(), any())).willReturn(
            Result.success(Unit),
        )

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.addressValidator).isInstanceOf(AddressField::class.java)
        assertThat(viewModel.buildingValidator).isInstanceOf(BuildingField::class.java)
        assertThat(viewModel.commentValidator).isInstanceOf(ControlledLengthField::class.java)
        assertThat(viewModel.zipCodeValidator).isInstanceOf(PostCodeField::class.java)
    }

    @Test
    fun should_be_prefilled_with_initialAddress_when_provided() {
        // Given
        val initialAddress = fullAddress

        // When
        val viewModel = createViewModel(initialAddress)

        // Then
        assertThat(viewModel.advice.get()).isEqualTo(
            initialAddress.addressInfo.adviceForDeliveryMan,
        )
        assertThat(viewModel.building.get()).isEqualTo(initialAddress.addressInfo.building)
        assertThat(viewModel.cityViewModel.city.get()).isEqualTo(
            initialAddress.addressInfo.cityName,
        )
        assertThat(viewModel.countryText.get()).isEqualTo(initialAddress.addressInfo.country.label)
        assertThat(viewModel.digicode.get()).isEqualTo(initialAddress.addressInfo.digiCode)
        assertThat(viewModel.isFavorite.get()).isEqualTo(initialAddress.isMainAddress)
        assertThat(viewModel.floorSelected).isEqualTo(initialAddress.addressInfo.floor)
        assertThat(viewModel.hasElevator.get()).isEqualTo(initialAddress.addressInfo.hasElevator)
        assertThat(viewModel.isFlat.get()).isEqualTo(initialAddress.addressInfo.isFlat)
        assertThat(viewModel.label.get()).isEqualTo(initialAddress.label)
        assertThat(viewModel.mainAddress.get()).isEqualTo(initialAddress.addressInfo.mainAddress)
        assertThat(viewModel.postBox.get()).isEqualTo(initialAddress.addressInfo.postBox)
        assertThat(viewModel.cityViewModel.zipCode.get()).isEqualTo(
            initialAddress.addressInfo.zipCode,
        )
    }

    @Test
    fun should_not_display_favorite_switch_visibility() {
        // Given
        val initialAddress = fullAddress

        // When
        val viewModel = createViewModel(initialAddress, true)

        // then
        assertThat(viewModel.favoriteAddressSwitcherVisibility.get()).isEqualTo(false)
    }

    @Test
    fun should_display_favorite_switch_visibility() {
        // Given
        val initialAddress = fullAddress.copy(isMainAddress = false)

        // When
        val viewModel = createViewModel(initialAddress, false)

        // then
        assertThat(viewModel.favoriteAddressSwitcherVisibility.get()).isEqualTo(true)
    }

    @Test
    fun should_upsert_through_interactor_when_validation_passes_with_no_modification() =
        runTest(testDispatcher) {
            // Given
            val initialAddress = fullAddress.copy(id = 12345)
            given(formValidator.validateForm()).willReturn(true)
            given(upsertShippingAddressInteractor.execute(any(), any(), any(), any())).willReturn(
                Result.success(Unit),
            )
            val viewModel = createViewModel(initialAddress)

            // When
            viewModel.validate()

            // Then
            assertThat(viewModel.isSubmitting.get()).isFalse()
            launch(testDispatcher) {
                verify(upsertShippingAddressInteractor).execute(
                    eq(12345),
                    eq(initialAddress.label),
                    eq(fullAddress.isMainAddress),
                    any(),
                )
            }
            viewModel.singleEvent.test {
                advanceUntilIdle()
                val item = awaitItem()
                assertThat(
                    item is AccountEditShippingAddressViewModel.SingleEvent.OnAddressSaveSuccess,
                )
            }
        }

    @Test
    fun should_not_invoke_interactor_when_address_is_not_validated() = runTest(testDispatcher) {
        // Given
        val viewModel = createViewModel()
        given(formValidator.validateForm()).willReturn(false)

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isFalse()
        verify(upsertShippingAddressInteractor, never()).execute(any(), any(), any(), any())
    }

    @Test
    fun should_execute_interactor_with_null_id_when_initial_address_did_not_exist() =
        runTest(testDispatcher) {
            // Given
            val viewModel = createViewModel()
            given(formValidator.validateForm()).willReturn(true)
            given(upsertShippingAddressInteractor.execute(any(), any(), any(), any())).willReturn(
                Result.success(Unit),
            )

            viewModel.label.set("Label")
            viewModel.isFavorite.set(true)
            viewModel.countryText.set(countries[0].label)
            viewModel.cityViewModel.zipCode.set("75011")
            viewModel.cityViewModel.city.set("Paris")
            viewModel.mainAddress.set("34 rue du chemin vert")

            // When
            viewModel.validate()

            // Then
            assertThat(viewModel.isSubmitting.get()).isFalse()
            viewModel.singleEvent.test {
                advanceUntilIdle()
                val item = awaitItem()
                assertThat(
                    item is AccountEditShippingAddressViewModel.SingleEvent.OnAddressSaveSuccess,
                )
            }
            verify(upsertShippingAddressInteractor).execute(
                isNull(),
                eq("Label"),
                eq(true),
                argThat {
                    it.cityName == "Paris" && it.mainAddress == "34 rue du chemin vert" && it.zipCode == "75011"
                },
            )
        }

    @Test
    fun should_not_be_submitting_when_error_happened() = runTest(testDispatcher) {
        // Given
        val viewModel = createViewModel(fullAddress)
        given(formValidator.validateForm()).willReturn(true)
        given(upsertShippingAddressInteractor.execute(any(), any(), any(), any())).willReturn(
            Result.failure(RuntimeException("Test Error")),
        )

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isFalse()
        viewModel.singleEvent.test {
            advanceUntilIdle()
            val item = awaitItem()
            assertThat(
                item is AccountEditShippingAddressViewModel.SingleEvent.OnAddressSaveFailure,
            )
            assertThat(
                (item as AccountEditShippingAddressViewModel.SingleEvent.OnAddressSaveFailure)
                    .throwable is RuntimeException,
            )
        }
    }

    @Test
    fun should_country_validator_accept_only_french_country_when_validating_non_France_country() {
        // Given
        val viewModel = createViewModel()

        // When
        val validate = viewModel.countryValidator.validate(Country("ANY", "Nowhere at all"), true)

        // Then
        assertThat(validate.value).isFalse()
        assertThat(validate.message).isEqualTo(R.string.account_address_only_default_country)
    }

    @Test
    fun should_country_validator_vaidate_when_country_is_France() {
        // Given
        val viewModel = createViewModel()

        // When
        val validate =
            viewModel.countryValidator.validate(defaultCountry, true)

        // Then
        assertThat(validate.value).isTrue()
    }

    /* ****************************************
     * Helpers
     * ****************************************/
    private val floors = mutableMapOf<Floor?, String>(
        null to "",
        Floor.GROUND to "RDC",
        Floor.FLOOR_1 to "Etage 1",
        Floor.FLOOR_2 to "Etage 2",
    )

    private fun createViewModel(
        initialAddress: UserAddress? = null,
        forceFavorite: Boolean = false,
    ) =
        AccountEditShippingAddressViewModel(
            countries = countries,
            initialAddress = initialAddress,
            validator = formValidator,
            upsertShippingAddressInteractor = upsertShippingAddressInteractor,
            editShippingAddressUseCase = editShippingAddressUseCase,
            userAddressesRepository = userAddressesRepository,
            forceFavorite = forceFavorite,
            restrictToStore = false,
            placeSearch = mock(),
            locationSource = mock(),
            floors = floors,
            application = getApplication(),
            backgroundDispatcher = testDispatcher,
        )
}
