package com.intermarche.moninter.ui.checkout.shipping

import com.intermarche.moninter.domain.account.Account.Country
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

}