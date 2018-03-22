package com.intermarche.moninter.ui.account.management.address

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.ui.Field.AddressField
import com.intermarche.moninter.ui.Field.BuildingField
import com.intermarche.moninter.ui.Field.CityField
import com.intermarche.moninter.ui.Field.ControlledLengthField
import com.intermarche.moninter.ui.Field.PostCodeField
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.checkout.shipping.Data.fullAddress
import com.intermarche.moninter.utils.given
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountEditViewModelTest {

    @Mock private lateinit var formValidator: FormValidator

    private val countries = listOf(
            Country("FRA", "France"),
            Country("GER", "Deutschland"),
            Country("UK", "England")
    )

    @Test
    fun should_trigger_form_validation_when_validate() {
        // Given
        val viewModel = AccountEditShippingAddressViewModel(countries = countries, initialAddress = null, validator = formValidator)
        given(formValidator.validateForm()).willReturn(true)

        // When
        viewModel.validate()

        // Then
        assertThat(viewModel.addressValidator).isInstanceOf(AddressField::class.java)
        assertThat(viewModel.buildingValidator).isInstanceOf(BuildingField::class.java)
        assertThat(viewModel.cityValidator).isInstanceOf(CityField::class.java)
        assertThat(viewModel.commentValidator).isInstanceOf(ControlledLengthField::class.java)
        assertThat(viewModel.zipCodeValidator).isInstanceOf(PostCodeField::class.java)

        verify(formValidator).validateForm()
    }

    @Test
    fun should_be_prefilled_with_initialAddress_when_provided() {
        // Given
        val initialAddress = fullAddress

        // When
        val viewModel = AccountEditShippingAddressViewModel(countries = countries, initialAddress = initialAddress, validator = formValidator)

        // Then
        assertThat(viewModel.advice.get()).isEqualTo(initialAddress.addressInfo.adviceForDeliveryMan)
        assertThat(viewModel.building.get()).isEqualTo(initialAddress.addressInfo.building)
        assertThat(viewModel.city.get()).isEqualTo(initialAddress.addressInfo.cityName)
        assertThat(viewModel.country.get()).isEqualTo(initialAddress.addressInfo.country)
        assertThat(viewModel.digicode.get()).isEqualTo(initialAddress.addressInfo.digiCode)
        assertThat(viewModel.isFavorite.get()).isEqualTo(initialAddress.isMainAddress)
        assertThat(viewModel.floor.get()).isEqualTo(initialAddress.addressInfo.floor)
        assertThat(viewModel.hasElevator.get()).isEqualTo(initialAddress.addressInfo.hasElevator)
        assertThat(viewModel.isFlat.get()).isEqualTo(initialAddress.addressInfo.isFlat)
        assertThat(viewModel.label.get()).isEqualTo(initialAddress.label)
        assertThat(viewModel.mainAddress.get()).isEqualTo(initialAddress.addressInfo.mainAddress)
        assertThat(viewModel.postBox.get()).isEqualTo(initialAddress.addressInfo.postBox)
        assertThat(viewModel.zipCode.get()).isEqualTo(initialAddress.addressInfo.zipCode)
    }

    // TODO add tests when validation happens. For now, validation does nothing more than validating the fields
}