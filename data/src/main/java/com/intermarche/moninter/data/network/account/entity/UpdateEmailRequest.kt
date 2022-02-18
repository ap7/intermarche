package com.intermarche.moninter.data.network.account.entity

data class UpdateEmailRequest(val email: String)
data class UpdatePasswordRequest(val oldPassword: String, val newPassword: String)
