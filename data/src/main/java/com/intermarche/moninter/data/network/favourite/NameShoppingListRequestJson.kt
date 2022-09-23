package com.intermarche.moninter.data.network.favourite

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class NameShoppingListRequestJson(@SerializedName("nom") val name: String)
