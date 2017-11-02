package com.intermarche.moninter.domain

interface UserProfile : OnlinePreferences, LocalPreferences {
    fun hasLoyaltyCard(): Boolean
    fun isLoyaltyPending(): Boolean
}

