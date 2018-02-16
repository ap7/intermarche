package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val itmConnectProvider: ItmConnectProvider) {

    fun signOut() {
        userSession.signOut()
    }

    fun getAccount(): Account? = userProfile.getAccount()

    fun getEndSessionUrl() = itmConnectProvider.authStateManager.getEndSessionUrl()
}