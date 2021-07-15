package com.intermarche.moninter.data.network.account

import com.google.common.truth.Truth
import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.data.network.account.management.asUserAddress
import com.intermarche.moninter.domain.account.UserAddress
import org.junit.Test


class MappingUserAddressTest {
    @Test
    fun should_parse_intermarche_address_as_user_address() {
        val addressJson = "{\n" +
                "    \"address1\": \"131 Avenue clémentel\",\n" +
                "    \"address2\": \" \",\n" +
                "    \"zipCode\": \"63460\",\n" +
                "    \"city\": \"Combronde\",\n" +
                "    \"country\": \"FRA\"\n" +
                "  }"
        val userAddressJson = Gson().fromJson(addressJson, UserAddressJson::class.java)
        Truth.assertThat(userAddressJson.asUserAddress(mapOf())).isNotNull()
    }
}