package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.entity.NewAccountJson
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
        isMainAddress = true,
    )

    val address1JsonNew = NewAccountJson.NewAddressJson(
        id = 12345,
        isMainAddress = true,
        type = NewAccountJson.AddressType.BILLING,
        floor = "1er étage",
        address = "mainAddress",
        building = "building",
        sublocality = "postBox",
        city = "Paris",
        country = "FRA",
        postalCode = "75001",
        label = "My Home",
        deliveryNote = "Beware wet soil",
        phoneNumber = "0623456789",
        mobilePhoneNumber = "0623456789",
        hasElevator = true,
        isFlat = true,
        lastName = "Michu",
        firstName = "Micheline",
        doorCode = "d161c0de",
        floorNumber = 1,
    )

    val address2JsonNew = NewAccountJson.NewAddressJson(
        id = 78945,
        isMainAddress = false,
        type = NewAccountJson.AddressType.DELIVERY,
        floor = "rez de chaussée",
        address = null,
        building = null,
        sublocality = null,
        city = "Chaource",
        country = "UK",
        postalCode = "10210",
        label = "Maison de campagne",
        phoneNumber = "0600000000",
        mobilePhoneNumber = "0623456789",
        lastName = "Michu",
        firstName = "Marcel",
        validity = UserAddressesJson.ValidityJson(
            valid = true,
            serviceProvider = "Dqe",
            verificationDate = "2021-10-14T15:22:48.31591",
            ignore = false,
            coordinates = null,
        ),
        floorNumber = 0,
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
            postBox = "BP 467",
        ),
        userInfo = UserInfo(
            firstName = "Marcèle",
            lastName = "Michu",
            mobilePhoneNumber = "0600000000",
            homePhoneNumber = "0100000000",
        ),
    )
}
