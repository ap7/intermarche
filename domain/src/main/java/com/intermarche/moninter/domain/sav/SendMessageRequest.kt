package com.intermarche.moninter.domain.sav

import androidx.annotation.Keep

@Keep
data class SendMessageRequest(val objet: String, val message: String, val commandNumber: String?)
