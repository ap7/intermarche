package com.intermarche.moninter.data

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile

class IntermarcheUserProfile(private val localPreferences: LocalPreferences,
                             private val onlinePreferences: OnlinePreferences) : UserProfile, OnlinePreferences by onlinePreferences, LocalPreferences by localPreferences {

    override fun isLoyaltyPending(): Boolean {
        return getAccount()!!.isLoyaltyPending
    }

    override fun hasLoyaltyCard(): Boolean {
        return getAccount()!!.loyaltyCard != null
    }
}