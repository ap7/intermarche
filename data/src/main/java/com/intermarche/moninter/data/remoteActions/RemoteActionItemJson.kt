package com.intermarche.moninter.data.remoteActions

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class RemoteActionItemJson(
    @SerializedName("reset") val restData: Boolean = false,
    @SerializedName("logout") val logout: Boolean = false,
)
