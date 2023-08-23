package com.intermarche.moninter.data.remoteActions

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class RemoteActionJson(
    @SerializedName("pdvs") val storeIds: List<String> = emptyList(),
    @SerializedName("actions") val actions: RemoteActionItemJson?,
)
