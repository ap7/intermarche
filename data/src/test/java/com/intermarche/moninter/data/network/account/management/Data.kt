package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressInfo
import com.intermarche.moninter.domain.account.address.UserInfo

/**
 * Created by alegianq on 06/03/18.
 */
object Data {
    val address1Json = UserAddressJson(
        address1 = "1er étage",
        address2 = "building",
        address3 = "mainAddress",
        address4 = "postBox",
        isCRAddress = true,
        isFlat = true,
        hasElevator = true,
        civility = "Mme",
        zipCode = "75001",
        adviceForDeliveryMan = "Beware wet soil",
        digiCode = "d161c0de",
        id = 12345,
        label = "My Home",
        mobilePhoneNumber = "0623456789",
        homePhoneNumber = "0623456789",
        lastName = "Michu",
        firstName = "Micheline",
        cityName = "Paris",
        countryCode = "FRA",
        isMainAddress = true
    )

    val address2Json = UserAddressJson(
        address1 = "rez de chaussée",
        address2 = null,
        address3 = null,
        address4 = null,
        isCRAddress = null,
        isFlat = null,
        hasElevator = null,
        civility = "M",
        zipCode = "10210",
        adviceForDeliveryMan = null,
        digiCode = null,
        id = 78945,
        label = "Maison de campagne",
        mobilePhoneNumber = "0623456789",
        homePhoneNumber = "0600000000",
        lastName = "Michu",
        firstName = "Marcel",
        cityName = "Chaource",
        countryCode = "UK",
        isMainAddress = false,
        validity = UserAddressesJson.ValidityJson(
            valid = true,
            serviceProvider = "Dqe",
            verificationDate = "2021-10-14T15:22:48.31591",
            ignore = false
        )
    )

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
