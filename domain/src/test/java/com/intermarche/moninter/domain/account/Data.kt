package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.auth.AuthProfile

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
}