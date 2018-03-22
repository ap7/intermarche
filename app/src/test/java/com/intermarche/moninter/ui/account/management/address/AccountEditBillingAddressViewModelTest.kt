package com.intermarche.moninter.ui.account.management.address

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.Field.AddressField
import com.intermarche.moninter.ui.Field.BuildingField
import com.intermarche.moninter.ui.Field.CityField
import com.intermarche.moninter.ui.Field.CountryField
import com.intermarche.moninter.ui.Field.PostCodeField
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressViewModel.Listener
import com.intermarche.moninter.ui.checkout.shipping.Data.fullAddress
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

    @Mock
    private lateinit var validator: FormValidator
    @Mock
    private lateinit var updateInteractor: UpdateUserBillingAddressInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_get_correct_validators_and_init_with_address_field_values_when_model_is_up() {
        // Given
        val initialAddress = fullAddress

        // When
        val viewModel = AccountEditBillingAddressViewModel(
                countries = countries,
                updateInteractor = updateInteractor,
                initialAddress = initialAddress,
                validator = validator
        )

        // Then
        assertThat(viewModel.city.get()).isEqualTo(initialAddress.addressInfo.cityName)
        assertThat(viewModel.zipCode.get()).isEqualTo(initialAddress.addressInfo.zipCode)
        assertThat(viewModel.country.get()).isEqualTo(initialAddress.addressInfo.country)
        assertThat(viewModel.floor.get()).isEqualTo(initialAddress.addressInfo.floor)
        assertThat(viewModel.postBox.get()).isEqualTo(initialAddress.addressInfo.postBox)
        assertThat(viewModel.building.get()).isEqualTo(initialAddress.addressInfo.building)

        assertThat(viewModel.addressValidator).isInstanceOf(AddressField::class.java)
        assertThat(viewModel.buildingValidator).isInstanceOf(BuildingField::class.java)
        assertThat(viewModel.cityValidator).isInstanceOf(CityField::class.java)
        assertThat(viewModel.countryValidator).isInstanceOf(CountryField::class.java)
        assertThat(viewModel.zipCodeValidator).isInstanceOf(PostCodeField::class.java)

    }

    @Test
    fun should_go_loading_when_validation_succeeded() {
        // Given
        val initialAddress = fullAddress
        val viewModel = AccountEditBillingAddressViewModel(
                countries = countries,
                updateInteractor = updateInteractor,
                initialAddress = initialAddress,
                validator = validator
        )
        given(validator.validateForm()).willReturn(true)
        given(updateInteractor.forceUpdateAddress(any(), any(), any(), any(), any(), any(), any()))
                .willReturn(Completable.create { /* Do nothing */ })

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isTrue()
        verify(updateInteractor).forceUpdateAddress(
                eq(initialAddress.addressInfo.mainAddress!!),
                eq(initialAddress.addressInfo.building),
                eq(initialAddress.addressInfo.cityName),
                eq(initialAddress.addressInfo.country),
                eq(initialAddress.addressInfo.floor),
                eq(initialAddress.addressInfo.zipCode),
                eq(initialAddress.addressInfo.postBox)
        )
    }

    @Test
    fun should_not_call_interactor_when_validation_failed() {
        // Given
        val initialAddress = fullAddress
        val viewModel = AccountEditBillingAddressViewModel(
                countries = countries,
                updateInteractor = updateInteractor,
                initialAddress = initialAddress,
                validator = validator
        )
        given(validator.validateForm()).willReturn(false)

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.isSubmitting.get()).isFalse()
        verify(updateInteractor, never()).forceUpdateAddress(any(), any(), any(), any(), any(), any(), any())
    }

    @Test
    fun should_invoke_listener_when_submission_failed() {
        // Given
        val initialAddress = fullAddress
        val viewModel = AccountEditBillingAddressViewModel(
                countries = countries,
                updateInteractor = updateInteractor,
                initialAddress = initialAddress,
                validator = validator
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
        val initialAddress = fullAddress
        val viewModel = AccountEditBillingAddressViewModel(
                countries = countries,
                updateInteractor = updateInteractor,
                initialAddress = initialAddress,
                validator = validator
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