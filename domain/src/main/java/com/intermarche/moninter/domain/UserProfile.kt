package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.Account
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.Store

interface UserProfile : OnlinePreferences, LocalPreferences {
    fun hasLoyaltyCard(): Boolean
    fun isLoyaltyPending(): Boolean
}

