package com.intermarche.moninter.domain.order

import com.google.gson.annotations.SerializedName

data class UnavailableTimeSlotErrorObject(@SerializedName("code") val code: String, @SerializedName("message") val msg: String) {
    companion object{
        const val UNAVAILABLE_TIME_SLOT = "UNAVAILABLE_SLOT"
    }
}
