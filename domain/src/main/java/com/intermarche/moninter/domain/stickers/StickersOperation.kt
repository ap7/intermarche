package com.intermarche.moninter.domain.stickers

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class StickersOperation(
        val code: String,
        val shortName: String?,
        val startDate: String,
        val earnEndDate: String,
        val burnEndDate: String,
        val status: Status,
        val earnCountDown: Int,
        val burnCountDown: Int,
        val title: String?,
        val logoUrl: String?,
        val color: String?,
        val description: String?,
        val modalityUrl: String?,
        val landingUrl: String,
        val bookingUrl: String?,
        val associatedStoreId: String?,
        var balance: Int = 0): Parcelable {

    enum class Status { EARN, END_OF_EARN, BURN_ONLY; }
}
