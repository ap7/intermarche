package com.intermarche.moninter.data.network.account.orders

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class TicketsRequestJson(
    @SerializedName("offset") val page: Int,
    @SerializedName("size") val size: Int,
)
