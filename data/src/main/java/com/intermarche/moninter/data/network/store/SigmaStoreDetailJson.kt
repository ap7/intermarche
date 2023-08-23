package com.intermarche.moninter.data.network.store

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

/**
 * This class is not fully imported as it contains much information we do not need for now, and we hope this model will
 * be merged into a common model
 */
@Keep
data class SigmaStoreDetailJson(
    @SerializedName("idIdentity") val id: Int,
    @SerializedName("codePdv") val storeId: String,
)
