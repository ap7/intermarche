package com.intermarche.moninter.ui.account

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Gender

object Data {
    val baseAccount = Account(
            isPro = false,
            email = "email@email.ml",
            password = "password",
            gender = Gender(1, "Male"),
            firstName = "firstName",
            lastName = "lastName",
            birthDate = "1970-01-01",
            phone = "0100000000",
            cellPhone = "0600000000",
            address = null,
            optins = null,
            corporation = null,
            storeId = "storeId",
            isLoyaltyPending = false,
            loyaltyCard = null
    )
}