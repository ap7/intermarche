package com.intermarche.moninter.ui.checkout.shipping

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import org.junit.Test

class UserAddressViewModelTest {

    @Test
    fun should_show_address3_as_principal_address_when_shown() {
        // Given
        val viewModel = UserAddressViewModel(address.copy(label ="My Label", addressInfo = address.addressInfo.copy(mainAddress = "33 rue du chemin vert", cityName = "Paris", zipCode = "75011")))

        // Then
        assertThat(viewModel.address).isEqualTo("33 rue du chemin vert")
        assertThat(viewModel.title).isEqualTo("My Label")
        assertThat(viewModel.city).isEqualTo("75011 Paris")
    }

}