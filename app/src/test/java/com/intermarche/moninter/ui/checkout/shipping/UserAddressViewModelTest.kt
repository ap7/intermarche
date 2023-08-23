package com.intermarche.moninter.ui.checkout.shipping

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import org.junit.Test

class UserAddressViewModelTest {

    @Test
    fun should_show_address3_as_principal_address_when_shown() {
        // Given
        val viewModel = UserAddressViewModel(
            address.copy(
                label = "My Label",
                addressInfo = address.addressInfo.copy(
                    mainAddress = "33 rue du chemin vert",
                    cityName = "Paris",
                    zipCode = "75011",
                ),
            ),
        )

        // Then
        assertThat(viewModel.address).isEqualTo("33 rue du chemin vert")
        assertThat(viewModel.title).isEqualTo("My Label")
        assertThat(viewModel.city).isEqualTo("75011 Paris")
    }

    @Test
    fun should_map_floors_properly_when_floor_information_available() {
        // Given
        val viewModel =
            UserAddressViewModel(address.copy(addressInfo = address.addressInfo.copy(floor = Floor.FLOOR_1)))

        // Then
        assertThat(viewModel.floor).isEqualTo(R.string.floor_1)
    }
}
