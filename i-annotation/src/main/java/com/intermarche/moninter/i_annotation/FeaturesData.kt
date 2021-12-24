package com.intermarche.moninter.i_annotation

import com.google.gson.annotations.SerializedName

data class FeaturesData(@SerializedName("features") val features: List<Feature>)
data class Feature(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("isEnabled") val isEnabled: Boolean
)
