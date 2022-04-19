package com.intermarche.moninter.domain

interface UserSession {

    fun isSignedIn(): Boolean

    fun signOut()

    fun isAccountMinimal(): Boolean
}
