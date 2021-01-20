package com.intermarche.moninter.domain.mobileLanding

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.lang.Exception
import java.util.*

@Parcelize
data class MobileLandingItem(
        @SerializedName("type") val type: String,
        @SerializedName("value") val value: String,
        @SerializedName("media") val media: String?,
        @SerializedName("color") val color: String?,
        @SerializedName("colorText") val colorText: String?,
        @SerializedName("actionType") val actionType: String?,
        @SerializedName("actionValue") val actionValue: String?,
        @SerializedName("isSticky") val isSticky: Boolean?,
        @SerializedName("rank") val rank: Int?
) : Parcelable

