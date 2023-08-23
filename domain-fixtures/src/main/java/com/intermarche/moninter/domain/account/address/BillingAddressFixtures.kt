package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.account.Account

val billingAddressFixture = BillingAddress(
    id = 7,
    address = "34 rue du chemin vert",
    zipCode = "75011",
    city = "Paris",
    country = Account.Country(Account.Country.FRANCE_CODE, "France"),
    building = null,
    sublocality = null,
    floor = Floor.FLOOR_2,
)

val userAddressesFixture = UserAddresses(
    billingAddresses = listOf(userAddressFixture),
    shippingAddresses = listOf(userAddressFixture),
)
