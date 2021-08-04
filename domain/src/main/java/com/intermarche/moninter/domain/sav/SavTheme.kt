package com.intermarche.moninter.domain.sav

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SavTheme(val type: String,
                    val label: String,
                    val commande: Boolean) : Parcelable