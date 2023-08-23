package com.intermarche.moninter.iannotation

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class FeaturesData(@SerializedName("features") val features: List<Feature>)

@Keep
data class Feature(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("isEnabled") val isEnabled: Boolean,
)
