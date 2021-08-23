package com.intermarche.moninter.data.network.dynamicui

import com.google.gson.annotations.SerializedName

data class DynamicUiItemJson (
        @SerializedName("id") val id : String,
        @SerializedName("textColor") val textColor : String,
        @SerializedName("isBold") val isBold : Boolean,
        @SerializedName("textAlignment") val textAlignment : String,
        @SerializedName("fontSize") val fontSize : Int,
        @SerializedName("textPosition") val textPosition: String?,
        @SerializedName("backgroundImage") val backgroundImage: String?,
        @SerializedName("squareImage") val gridImage: String?
)

data class DynamicUiJson(
        @SerializedName("home") val homeDynamicUiJson : List<DynamicUiItemJson>,
        @SerializedName("rayons") val rayonDynamicUiJson : List<DynamicUiItemJson>
)
