package com.intermarche.moninter.ui.checkout.shipping

import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserInfo

object Data {
    val address: UserAddress = UserAddress(id = 1, label = "My Address", isMainAddress = false,
                                           addressInfo = UserAddressInfo(
                                                   mainAddress = "Adress",
                                                   country = Country("FRA","France"),
                                                   cityName = "Paris",
                                                   zipCode = "75001"
                                           ),
                                           userInfo = UserInfo(
                                                   firstName = "Marcel",
                                                   lastName = "Michu"
                                           ))

    val fullAddress: UserAddress = UserAddress(id = 1, label = "My Full Address", isMainAddress = true,
                                           addressInfo = UserAddressInfo(
                                                   mainAddress = "Adress",
                                                   floor = Floor.GROUND,
                                                   isGroundFloor = true,
                                                   building = "G1",
                                                   isFlat = true,
                                                   hasElevator = true,
                                                   country = Country("FRA","France"),
                                                   cityName = "Paris",
                                                   zipCode = "75001",
                                                   postBox = "BP447",
                                                   digiCode = "12345",
                                                   adviceForDeliveryMan = "Beware, wet floor !",
                                                   cityId = 1
                                           ),
                                           userInfo = UserInfo(
                                                   firstName = "Marcel",
                                                   lastName = "Michu",
                                                   mobilePhoneNumber = "0600000000",
                                                   homePhoneNumber = "01000000000"
                                           ))

}