package com.intermarche.moninter.domain.account

val Account.fullName: String
    get() = "$firstName $lastName"