package com.intermarche.moninter.data.product.endcap

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class EndCapRequestJson(
    @SerializedName("idFamille") val familyId: Int,
    @SerializedName("listEans") val eans: List<String>,
)
