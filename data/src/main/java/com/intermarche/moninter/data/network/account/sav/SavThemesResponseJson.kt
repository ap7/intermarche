package com.intermarche.moninter.data.network.account.sav

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.sav.SavTheme

data class SavThemesListJson(@SerializedName("thematiques") val listSavThemeJson: List<SavThemeJson>)
data class SavThemeJson(@SerializedName("type") val type: String,
                        @SerializedName("label") val label: String,
                        @SerializedName("commande") val commande: Boolean = false)

fun SavThemeJson.toSavTheme(): SavTheme {
    return SavTheme(type = type, label = label, commande = commande)
}
