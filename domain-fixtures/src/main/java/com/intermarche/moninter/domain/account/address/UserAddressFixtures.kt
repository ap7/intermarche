package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.account.Account

val userAddressFixture = UserAddress(
    id = 1,
    label = "My Address",
    isMainAddress = false,
    addressInfo = UserAddressInfo(
        mainAddress = "Adress",
        country = Account.Country("FRA", "France"),
        cityName = "Paris",
        zipCode = "75001",
    ),
    userInfo = UserInfo(
        firstName = "Marcel",
        lastName = "Michu",
    ),
)

fun UserAddress.fixtureInvalid() = copy(addressInfo = addressInfo.copy(isValid = false))

fun UserAddress.fixtureSupplement() = copy(addressInfo = addressInfo.copy(postBox = "Bat 1"))
