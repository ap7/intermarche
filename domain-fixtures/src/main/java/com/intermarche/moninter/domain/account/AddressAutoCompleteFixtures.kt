package com.intermarche.moninter.domain.account

val addressAutoCompleteFixture = AddressAutoComplete(
    postalCode = "92230",
    city = "Châtillon",
    streetNumber = "123",
    streetName = "Avenue de la République",
    country = "FRA",
    streetId = "1234",
    longitude = null,
    latitude = null,
    checksum = "AZERTY="
)

fun AddressAutoComplete.noStreetNumberFixture() = copy(
    streetNumber = "",
    streetNumberList = listOf("1", "2", "3")
)

fun AddressAutoComplete.streetNumberFixture(streetNumber: String) =
    copy(streetNumber = streetNumber, streetNumberList = listOf(streetNumber))
