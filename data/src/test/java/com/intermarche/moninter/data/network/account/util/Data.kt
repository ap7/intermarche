package com.intermarche.moninter.data.network.account.util

import com.intermarche.moninter.domain.account.address.AddressAutoComplete

object Data {
    val addressJsonValid = AddressJson(
        postalCode = "92230",
        city = "Châtillon",
        streetNumber = "123",
        streetName = "Avenue de la République",
        label = "123 Avenue de la République 92230 Châtillon",
        country = "FRA",
        validStreetNumber = true,
        streetId = "1234",
        longitude = null,
        latitude = null,
        checksum = "AZERTY=",
        streetNumberList = listOf("1"),
        locality = null,
        type = null,
    )

    val addressJsonManyStreetNumbers = AddressJson(
        postalCode = "92230",
        city = "Châtillon",
        streetNumber = "",
        streetName = "Avenue de la République",
        label = "Avenue de la République 92230 Châtillon",
        country = "FRA",
        validStreetNumber = true,
        streetId = "1234",
        longitude = null,
        latitude = null,
        checksum = "AZERTY=",
        streetNumberList = listOf("1", "2", "123"),
        locality = null,
        type = null,
    )

    val addressJsonIncomplete = AddressJson(
        postalCode = null,
        city = "Châtillon",
        streetNumber = "123",
        streetName = "Avenue de la République",
        label = "11123 Avenue de la République 92230 Châtillon",
        country = "FRA",
        validStreetNumber = false,
        streetId = "1234",
        longitude = null,
        latitude = null,
        checksum = null,
        streetNumberList = listOf("1", "2", "123"),
        locality = null,
        type = null,
    )

    val addressJsonInvalid2 = AddressJson(
        postalCode = "92230",
        city = "Châtillon",
        streetNumber = "11123",
        streetName = "Avenue de la République",
        label = "11123 Avenue de la République 92230 Châtillon",
        country = "FRA",
        validStreetNumber = false,
        streetId = "1234",
        longitude = null,
        latitude = null,
        checksum = "AZERTY=",
        streetNumberList = listOf("1", "2", "123"),
        locality = null,
        type = null,
    )

    val addressAutoComplete = AddressAutoComplete(
        postalCode = "92230",
        city = "Châtillon",
        streetNumber = "123",
        streetName = "Avenue de la République",
        country = "FRA",
        streetId = "1234",
        longitude = null,
        latitude = null,
        checksum = "AZERTY=",
    )
}
