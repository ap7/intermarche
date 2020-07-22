package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.Account.Corporation
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.auth.AuthProfile
import org.threeten.bp.LocalDate

object Data {
    val authProfile = AuthProfile("accessToken", "accountId")
    val address = UserAddress(
            label = "Principal",
            isMainAddress = true,
            addressInfo = UserAddressInfo(
                    floor = Floor.FLOOR_2,
                    zipCode = "75001",
                    digiCode = "Digicode",
                    hasElevator = true,
                    cityName = "Paris",
                    adviceForDeliveryMan = "Caution !",
                    isFlat = true,
                    isGroundFloor = false,
                    building = "Bat G1",
                    country = Country("FRA", "France"),
                    mainAddress = "33 rue du chemin vert",
                    postBox = "BP 467"
            ),
            userInfo = UserInfo(
                    firstName = "Marcèle",
                    lastName = "Michu",
                    mobilePhoneNumber = "0600000000",
                    homePhoneNumber = "0100000000"
            )
    )
    val billingAddress = BillingAddress("34 rue du chemin vert", "75011", "Paris", Country(Country.FRANCE_CODE, "France"), null, null, Floor.FLOOR_2)

    val proAccount = Account(
            isPro = true,
            email = "pro@pro.fr",
            password = "password",
            gender = Account.Gender(1, "Unknown"),
            address = billingAddress,
            birthDate = null,
            cellPhone = null,
            corporation = Corporation("DigitasLBI", "123456789"),
            firstName = "FirstName",
            lastName = "LastName",
            isLoyaltyPending = false,
            loyaltyCard = null,
            optins = null,
            phone = "0100000000",
            storeId = "StoreId"
    )

    val partAccount = Account(
            isPro = false,
            email = "part@part.fr",
            password = "password",
            gender = Account.Gender(1, "Unknown"),
            address = billingAddress,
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
            optOuts = OptOuts()
    )

    val loyaltyCard = LoyaltyCard("123456789", "65787")
}