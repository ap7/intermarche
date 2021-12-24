package com.intermarche.moninter.data.remoteActions

import com.google.gson.annotations.SerializedName

data class RemoteActionJson(
    @SerializedName("pdvs") val storeIds: List<String> = emptyList(),
    @SerializedName("actions") val actions: RemoteActionItemJson?
)
