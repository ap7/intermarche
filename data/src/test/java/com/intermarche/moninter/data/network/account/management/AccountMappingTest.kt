package com.intermarche.moninter.data.network.account.management

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.account.entity.NewAccountJson
import com.intermarche.moninter.data.network.account.management.Data.address1JsonNew
import com.intermarche.moninter.data.network.account.management.Data.address2JsonNew
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.Floor
import org.junit.Test

class AccountMappingTest {

    private val france = Country("FRA", "France")
    private val england = Country("UK", "England")
    private val countries = listOf(france, england)

    @Test
    fun should_map_empty_userAddresses_when_no_data() {
        // Given
        val addressesJson = listOf<NewAccountJson.NewAddressJson>()

        // When
        val (billingAddresses, shippingAddresses) = addressesJson.toUserAddresses(countries)

        // Then
        assertThat(billingAddresses).isEmpty()
        assertThat(shippingAddresses).isEmpty()
    }

    @Test
    fun should_map_full_address_when_data_is_present() {
        // Given
        val addressesJson = listOf(address1JsonNew, address2JsonNew)
        // When
        val (billingAddresses, shippingAddresses) = addressesJson.toUserAddresses(countries)

        // Then
        assertThat(billingAddresses).hasSize(1)
        assertThat(billingAddresses[0].id).isEqualTo(address1JsonNew.id)
        assertThat(billingAddresses[0].isMainAddress).isTrue()
        assertThat(billingAddresses[0].label).isEqualTo(address1JsonNew.label)
        assertThat(billingAddresses[0].addressInfo.floor).isEqualTo(Floor.FLOOR_1)
        assertThat(billingAddresses[0].addressInfo.building).isEqualTo(address1JsonNew.building)
        assertThat(billingAddresses[0].addressInfo.mainAddress).isEqualTo(address1JsonNew.address)
        assertThat(billingAddresses[0].addressInfo.postBox).isEqualTo(address1JsonNew.sublocality)
        assertThat(billingAddresses[0].addressInfo.adviceForDeliveryMan).isEqualTo(address1JsonNew.deliveryNote)
        assertThat(billingAddresses[0].addressInfo.cityName).isEqualTo(address1JsonNew.city)
        assertThat(billingAddresses[0].addressInfo.country).isEqualTo(france)
        assertThat(billingAddresses[0].addressInfo.digiCode).isEqualTo(address1JsonNew.doorCode)
        assertThat(billingAddresses[0].addressInfo.hasElevator).isTrue()
        assertThat(billingAddresses[0].addressInfo.isFlat).isTrue()
        assertThat(billingAddresses[0].addressInfo.isValid).isFalse()
        assertThat(billingAddresses[0].userInfo.firstName).isEqualTo(address1JsonNew.firstName)
        assertThat(billingAddresses[0].userInfo.lastName).isEqualTo(address1JsonNew.lastName)
        assertThat(billingAddresses[0].userInfo.homePhoneNumber).isEqualTo(address1JsonNew.phoneNumber)
        assertThat(billingAddresses[0].userInfo.mobilePhoneNumber).isEqualTo(address1JsonNew.mobilePhoneNumber)

        assertThat(shippingAddresses).hasSize(1)
        assertThat(shippingAddresses[0].id).isEqualTo(address2JsonNew.id)
        assertThat(shippingAddresses[0].label).isEqualTo(address2JsonNew.label)
        assertThat(shippingAddresses[0].isMainAddress).isFalse()
        assertThat(shippingAddresses[0].addressInfo.floor).isNotNull()
        assertThat(shippingAddresses[0].addressInfo.building).isNull()
        assertThat(shippingAddresses[0].addressInfo.mainAddress).isNull()
        assertThat(shippingAddresses[0].addressInfo.postBox).isNull()
        assertThat(shippingAddresses[0].addressInfo.adviceForDeliveryMan).isNull()
        assertThat(shippingAddresses[0].addressInfo.cityName).isEqualTo(address2JsonNew.city)
        assertThat(shippingAddresses[0].addressInfo.country).isEqualTo(england)
        assertThat(shippingAddresses[0].addressInfo.digiCode).isNull()
        assertThat(shippingAddresses[0].addressInfo.hasElevator).isFalse()
        assertThat(shippingAddresses[0].addressInfo.isFlat).isFalse()
        assertThat(shippingAddresses[0].addressInfo.isValid).isTrue()
        assertThat(shippingAddresses[0].userInfo.firstName).isEqualTo(address2JsonNew.firstName)
        assertThat(shippingAddresses[0].userInfo.lastName).isEqualTo(address2JsonNew.lastName)
        assertThat(shippingAddresses[0].userInfo.homePhoneNumber).isEqualTo(address2JsonNew.phoneNumber)
        assertThat(shippingAddresses[0].userInfo.mobilePhoneNumber).isEqualTo(address2JsonNew.mobilePhoneNumber)
    }

    @Test
    fun should_map_optins_json_to_domain() {
        // Given
        val optinsJson = NewAccountJson.OptinsJson(
            smsItm = false,
            emailItm = false,
            smsPartners = false,
            emailPartners = false,
            prefSES = false,
            mail = true,
        )
        val expected = Account.Optins(
            email = null,
            mail = true,
            sms = null,
            shareDetails = null,
            groupement = null,
            emailItm = false,
            emailPartner = false,
            smsItm = false,
            smsPartner = false,
            smartConso = false,
        )
        // When
        val optins = optinsJson.toOptIns()
        // Then
        Truth.assertThat(optins).isEqualTo(expected)
    }
}
