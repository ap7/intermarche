package com.intermarche.moninter.data.network.account.entity

import androidx.annotation.Keep

@Keep
data class UpdateEmailRequest(val email: String)

@Keep
data class UpdatePasswordRequest(val oldPassword: String, val newPassword: String)
