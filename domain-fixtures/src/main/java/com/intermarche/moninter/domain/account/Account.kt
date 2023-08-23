package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.address.billingAddressFixture
import org.threeten.bp.LocalDate

val accountFixture = Account(
    isPro = false,
    email = "part@part.fr",
    password = "password",
    gender = Account.Gender(1, "Unknown"),
    address = billingAddressFixture,
    birthDate = LocalDate.of(2000, 1, 1),
    cellPhone = null,
    corporation = null,
    firstName = "FirstName",
    lastName = "LastName",
    isLoyaltyPending = false,
    loyaltyCard = null,
    optins = null,
    phone = "0100000000",
    storeId = "StoreId",
    optOuts = Account.OptOuts(),
    nif = null,
)
