package com.intermarche.moninter.domain.loyalty

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.utils.DateFormatter
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDate

@Keep
@Parcelize
data class LoyaltyTosData(
    val dateOfAcceptation: String = DateFormatter.format(LocalDate.now()),
    val code: String,
    val version: String,
) : Parcelable
