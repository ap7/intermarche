package com.intermarche.moninter.domain.account.address

val addressAutoCompleteFixture = AddressAutoComplete(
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

fun AddressAutoComplete.noStreetNumberFixture() = copy(
    streetNumber = "",
    streetNumberList = listOf("1", "2", "3"),
)

fun AddressAutoComplete.streetNumberFixture(streetNumber: String) =
    copy(streetNumber = streetNumber, streetNumberList = listOf(streetNumber))

val addressSupplementFixture = AddressSupplement(
    longitude = 2.297966,
    latitude = 48.805903,
    supplements = listOf("Bat A", "Bat B"),
    checksum = "AZERTY=",
)
