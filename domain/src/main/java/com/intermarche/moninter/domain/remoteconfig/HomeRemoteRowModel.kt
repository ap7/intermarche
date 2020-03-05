package com.intermarche.moninter.domain.remoteconfig

import com.google.gson.annotations.SerializedName

data class HomeRemoteRowModel(
        @SerializedName("backgroundColor")
        val backgroundColor: String?,
        @SerializedName("backgroundImage")
        val backgroundImage: String?,
        @SerializedName("cta")
        val cta: String?,
        @SerializedName("image")
        val image: String?,
        @SerializedName("link")
        val link: String?,
        @SerializedName("message")
        val message: String?,
        @SerializedName("position")
        val position: Position,
        @SerializedName("template")
        val template: String?,
        @SerializedName("textColor")
        val textColor: String?,
        @SerializedName("title")
        val title: String?
)

data class Position(
        @SerializedName("from")
        val from: String,
        @SerializedName("index")
        val index: Int
) {
    companion object{
        const val FROM_BOTTOM = "bottom"
        const val FROM_TOP = "top"
    }
}