package com.intermarche.moninter.data.network.home

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel


data class EditoResponse(
        @SerializedName("home")
        val home: List<HomeRemoteRowModel>
)

