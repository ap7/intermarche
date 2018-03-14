package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson

/**
 * Created by alegianq on 06/03/18.
 */
object Data {
    val address1Json = UserAddressJson(
            address1 = "1er étage",
            address2 = "building",
            address3 = "mainAddress",
            address4 = "postBox",
            isGroundFloor = true,
            isFlat = true,
            hasElevator = true,
            civility = "Mme",
            zipCode = "75001",
            adviceForDeliveryMan = "Beware wet soil",
            digiCode = "d161c0de",
            id = 12345,
            cityId = 75001,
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
            isGroundFloor = null,
            isFlat = null,
            hasElevator = null,
            civility = "M",
            zipCode = "10210",
            adviceForDeliveryMan = null,
            digiCode = null,
            id = 78945,
            cityId = 11111,
            label = "Maison de campagne",
            mobilePhoneNumber = "0623456789",
            homePhoneNumber = "0600000000",
            lastName = "Michu",
            firstName = "Marcel",
            cityName = "Chaource",
            countryCode = "UK",
            isMainAddress = false
    )

}