package com.intermarche.moninter.domain.sav

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class SavTheme(val type: String,
                    val label: String,
                    val commande: Boolean) : Parcelable