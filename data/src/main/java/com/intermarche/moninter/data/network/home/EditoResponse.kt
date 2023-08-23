package com.intermarche.moninter.data.network.home

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel

@Keep
data class EditoResponse(
    @SerializedName("home")
    val home: List<HomeRemoteRowModel>,
)
