package com.intermarche.moninter.domain.sav

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class SavTheme(
    val type: String,
    val label: String,
    val commande: Boolean,
) : Parcelable
