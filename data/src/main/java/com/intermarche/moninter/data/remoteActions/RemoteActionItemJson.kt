package com.intermarche.moninter.data.remoteActions

import com.google.gson.annotations.SerializedName

data class RemoteActionItemJson(
    @SerializedName("reset") val restData: Boolean = false,
    @SerializedName("logout") val logout: Boolean = false
)
