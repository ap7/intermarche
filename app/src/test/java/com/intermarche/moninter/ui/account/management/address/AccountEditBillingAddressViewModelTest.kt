package com.intermarche.moninter.ui.account.management.address

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressViewModel.Listener
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.CountryField
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.ui.shared.views.form.Field.SublocalityField
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountEditBillingAddressViewModelTest {

    private val countries = listOf(Country("FRA", "France"), Country("UK", "England"))
    private val floors = mutableMapOf<Floor?, String>(
        null to "",
        Floor.GROUND to "RDC",
        Floor.FLOOR_1 to "Etage 1",
        Floor.FLOOR_2 to "Etage 2"
    )

    @Mock
    private lateinit var validator: FormValidator

    @Mock
    private lateinit var updateInteractor: UpdateUserBillingAddressInteractor

    @Mock
    private lateinit var placeSearch: PlaceSearch

    @Mock
    private lateinit var locationSource: LocationSource

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_get_correct_validators_and_init_with_address_field_values_when_model_is_up() {
        // Given
        val initialAddress = onlineAccount.address!!

        // When
        val viewModel = AccountEditBillingAddressViewModel(
            countries = countries,
            updateInteractor = updateInteractor,
            initialAddress = initialAddress,
            validator = validator,
            placeSearch = placeSearch,
            locationSource = locationSource,
            floors = floors,
            mock()
        )

        // Then
        assertThat(viewModel.city.get()).isEqualTo(initialAddress.city)
        assertThat(viewModel.zipCode.get()).isEqualTo(initialAddress.zipCode)
        assertThat(viewModel.countryText.get()).isEqualTo(initialAddress.country.label)
        assertThat(viewModel.floorSelected).isEqualTo(initialAddress.floor)
        assertThat(viewModel.postBox.get()).isEqualTo(initialAddress.sublocality)
        assertThat(viewModel.building.get()).isEqualTo(initialAddress.building)

        assertThat(viewModel.addressValidator).isInstanceOf(AddressField::class.java)
        assertThat(viewModel.buildingValidator).isInstanceOf(BuildingField::class.java)
        assertThat(viewModel.cityValidator).isInstanceOf(CityField::class.java)
        assertThat(viewModel.countryValidator).isInstanceOf(CountryField::class.java)
        assertThat(viewModel.zipCodeValidator).isInstanceOf(PostCodeField::class.java)
        assertThat(viewModel.postBoxValidator).isInstanceOf(SublocalityField::class.java)
    }

    @Test
    fun should_go_loading_when_validation_succeeded() {
        // Given
        val initialAddress = onlineAccount.address!!
        val viewModel = AccountEditBillingAddressViewModel(
            countries = countries,
            updateInteractor = updateInteractor,
            initialAddress = initialAddress,
            validator = validator,
            placeSearch = placeSearch,
            locationSource = locationSource,
            floors = floors,
            application = mock()
        )
        given(validator.validateForm()).willReturn(true)
        given(updateInteractor.forceUpdateAddress(any(), any(), any(), any(), any(), any(), any()))
            .willReturn(Completable.create { /* Do nothing */ })

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isTrue()
        verify(updateInteractor).forceUpdateAddress(
            eq(initialAddress.address),
            eq(initialAddress.building),
            eq(initialAddress.city),
            eq(initialAddress.country),
            eq(initialAddress.floor),
            eq(initialAddress.zipCode),
            eq(initialAddress.sublocality)
        )
    }

    @Test
    fun should_not_call_interactor_when_validation_failed() {
        // Given
        val initialAddress = onlineAccount.address!!
        val viewModel = AccountEditBillingAddressViewModel(
            countries = countries,
            updateInteractor = updateInteractor,
            initialAddress = initialAddress,
            validator = validator,
            placeSearch = placeSearch,
            locationSource = locationSource,
            floors = floors,
            application = mock()
        )
        given(validator.validateForm()).willReturn(false)

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isFalse()
        verify(updateInteractor, never()).forceUpdateAddress(
            any(),
            any(),
            any(),
            any(),
            any(),
            any(),
            any()
        )
    }

    @Test
    fun should_invoke_listener_when_submission_failed() {
        // Given
        val initialAddress = onlineAccount.address!!
        val viewModel = AccountEditBillingAddressViewModel(
            countries = countries,
            updateInteractor = updateInteractor,
            initialAddress = initialAddress,
            validator = validator,
            placeSearch = placeSearch,
            locationSource = locationSource,
            floors = floors,
            application = mock()
        )
        val listener = mock<Listener>()
        viewModel.listener = listener

        given(validator.validateForm()).willReturn(true)
        given(updateInteractor.forceUpdateAddress(any(), any(), any(), any(), any(), any(), any()))
            .willReturn(Completable.error(RuntimeException("Test error")))

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isFalse()
        verify(listener).onSaveError(argThat { it is RuntimeException })
        verifyNoMoreInteractions(listener)
    }

    @Test
    fun should_invoke_listener_when_submission_succeeded() {
        // Given
        val initialAddress = onlineAccount.address!!
        val viewModel = AccountEditBillingAddressViewModel(
            countries = countries,
            updateInteractor = updateInteractor,
            initialAddress = initialAddress,
            validator = validator,
            placeSearch = placeSearch,
            locationSource = locationSource,
            floors = floors,
            application = mock()
        )
        val listener = mock<Listener>()
        viewModel.listener = listener

        given(validator.validateForm()).willReturn(true)
        given(updateInteractor.forceUpdateAddress(any(), any(), any(), any(), any(), any(), any()))
            .willReturn(Completable.complete())

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isFalse()
        verify(listener).onAddressSaved()
        verifyNoMoreInteractions(listener)
    }
}
