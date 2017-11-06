package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.core.UserSession
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.ShoppingCart

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val shoppinCart: ShoppingCart) {


    fun signOut() {
        shoppinCart.clear()
        userSession.signOut()
    }

    fun getAccount(): Account {
        return userProfile.getAccount()!!
    }
}