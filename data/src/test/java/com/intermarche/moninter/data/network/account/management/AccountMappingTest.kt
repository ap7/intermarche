package com.intermarche.moninter.data.network.account.management

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.account.management.Data.address1Json
import com.intermarche.moninter.data.network.account.management.Data.address2Json
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Floor
import org.junit.Before
import org.junit.Test

class AccountMappingTest {

    private val france = Country("FRA", "France")
    private val england = Country("UK", "England")
    private val countries = listOf(france, england)

    @Test
    fun should_map_empty_userAddresses_when_no_data() {
        // Given
        val addressesJson = UserAddressesJson(
                billingAddresses = null,
                shippingAddresses = null
        )

        // When
        val (billingAddresses, shippingAddresses) = addressesJson.toUserAddresses(countries)

        // Then
        assertThat(billingAddresses).isEmpty()
        assertThat(shippingAddresses).isEmpty()
    }

    @Test
    fun should_map_full_address_when_data_is_present() {
        // Given
        val addressesJson = UserAddressesJson(
                billingAddresses = listOf(address1Json),
                shippingAddresses = listOf(address2Json)
        )

        // When
        val (billingAddresses, shippingAddresses) = addressesJson.toUserAddresses(countries)

        // Then
        assertThat(billingAddresses).hasSize(1)
        assertThat(billingAddresses[0].id).isEqualTo(address1Json.id)
        assertThat(billingAddresses[0].isMainAddress).isTrue()
        assertThat(billingAddresses[0].label).isEqualTo(address1Json.label)
        assertThat(billingAddresses[0].addressInfo.floor).isEqualTo(Floor.FLOOR_1)
        assertThat(billingAddresses[0].addressInfo.building).isEqualTo(address1Json.address2)
        assertThat(billingAddresses[0].addressInfo.mainAddress).isEqualTo(address1Json.address3)
        assertThat(billingAddresses[0].addressInfo.postBox).isEqualTo(address1Json.address4)
        assertThat(billingAddresses[0].addressInfo.adviceForDeliveryMan).isEqualTo(address1Json.adviceForDeliveryMan)
        assertThat(billingAddresses[0].addressInfo.cityName).isEqualTo(address1Json.cityName)
        assertThat(billingAddresses[0].addressInfo.country).isEqualTo(france)
        assertThat(billingAddresses[0].addressInfo.digiCode).isEqualTo(address1Json.digiCode)
        assertThat(billingAddresses[0].addressInfo.hasElevator).isTrue()
        assertThat(billingAddresses[0].addressInfo.isFlat).isTrue()
        assertThat(billingAddresses[0].userInfo.firstName).isEqualTo(address1Json.firstName)
        assertThat(billingAddresses[0].userInfo.lastName).isEqualTo(address1Json.lastName)
        assertThat(billingAddresses[0].userInfo.homePhoneNumber).isEqualTo(address1Json.homePhoneNumber)
        assertThat(billingAddresses[0].userInfo.mobilePhoneNumber).isEqualTo(address1Json.mobilePhoneNumber)

        assertThat(shippingAddresses).hasSize(1)
        assertThat(shippingAddresses[0].id).isEqualTo(address2Json.id)
        assertThat(shippingAddresses[0].label).isEqualTo(address2Json.label)
        assertThat(shippingAddresses[0].isMainAddress).isFalse()
        assertThat(shippingAddresses[0].addressInfo.floor).isEqualTo(Floor.GROUND)
        assertThat(shippingAddresses[0].addressInfo.building).isNull()
        assertThat(shippingAddresses[0].addressInfo.mainAddress).isNull()
        assertThat(shippingAddresses[0].addressInfo.postBox).isNull()
        assertThat(shippingAddresses[0].addressInfo.adviceForDeliveryMan).isNull()
        assertThat(shippingAddresses[0].addressInfo.cityName).isEqualTo(address2Json.cityName)
        assertThat(shippingAddresses[0].addressInfo.country).isEqualTo(england)
        assertThat(shippingAddresses[0].addressInfo.digiCode).isNull()
        assertThat(shippingAddresses[0].addressInfo.hasElevator).isFalse()
        assertThat(shippingAddresses[0].addressInfo.isFlat).isFalse()
        assertThat(shippingAddresses[0].userInfo.firstName).isEqualTo(address2Json.firstName)
        assertThat(shippingAddresses[0].userInfo.lastName).isEqualTo(address2Json.lastName)
        assertThat(shippingAddresses[0].userInfo.homePhoneNumber).isEqualTo(address2Json.homePhoneNumber)
        assertThat(shippingAddresses[0].userInfo.mobilePhoneNumber).isEqualTo(address2Json.mobilePhoneNumber)

    }

    @Test
    fun should_map_optins_json_to_domain() {
        // Given
        val optinsJson = listOf(AccountJson.OptinJson("courrier", true),
                                AccountJson.OptinJson("optIn1", true),
                                AccountJson.OptinJson("fixe", false),
                                AccountJson.OptinJson("mobile", false),
                                AccountJson.OptinJson("optIn2", true),
                                AccountJson.OptinJson("partenaires", true),
                                AccountJson.OptinJson("emailITM", false),
                                AccountJson.OptinJson("smsITM", false),
                                AccountJson.OptinJson("emailGrptPrn", false),
                                AccountJson.OptinJson("smsGrptPrn", false))
        val expected = Account.Optins(email = true,
                                      mail = true,
                                      sms = false,
                                      shareDetails = true,
                                      groupement = true,
                                      emailItm = false,
                                      emailPartner = false,
                                      smsItm = false,
                                      smsPartner = false)
        // When
        val optins = optinsJson.toOptIns()
        // Then
        Truth.assertThat(optins).isEqualTo(expected)
    }
}