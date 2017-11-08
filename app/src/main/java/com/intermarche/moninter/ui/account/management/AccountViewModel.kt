package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.core.UserSession
import com.intermarche.moninter.domain.BusEvent.SignoutEvent
import com.intermarche.moninter.domain.RxBus
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val eventBus: RxBus) {


    fun signOut() {
        eventBus.publish(SignoutEvent())
        userSession.signOut()
    }

    fun getAccount(): Account? {
        return userProfile.getAccount()
    }
}