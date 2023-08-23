package com.intermarche.moninter.domain.checkout

import androidx.annotation.Keep

@Keep
enum class CBPaymentStatus {
    SUCCESS,
    CANCEL,
    FAIL,
    FAIL_SECURITY,
    TIMEOUT,
    ERROR,
}
