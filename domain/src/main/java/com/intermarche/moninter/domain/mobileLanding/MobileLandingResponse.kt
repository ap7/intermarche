package com.intermarche.moninter.domain.mobileLanding

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.lang.Exception
import java.util.*

@Parcelize
data class MobileLandingItem(
        @SerializedName("type") val type: Type,
        @SerializedName("value") val value: String,
        @SerializedName("media") val media: String?,
        @SerializedName("color") val color: String?,
        @SerializedName("colorText") val colorText: String?,
        @SerializedName("actionType") val actionType: String?,
        @SerializedName("actionValue") val actionValue: String?,
        @SerializedName("isSticky") val isSticky: Boolean?,
        @SerializedName("rank") val rank: Int?,
        @SerializedName("prefix") val prefix: String?,
        @SerializedName("height") val height: Int?,
        @SerializedName("width") val width: Int?
) : Parcelable {
    enum class Type {
        @SerializedName("title") TITLE,
        @SerializedName("banner") BANNER,
        @SerializedName("headerTitle") HEADER_TITLE,
        @SerializedName("header") HEADER,
        @SerializedName("paragraph") PARAGRAPH,
        @SerializedName("image") IMAGE,
        @SerializedName("primaryAction") PRIMARY_ACTION,
        @SerializedName("secondaryAction") SECONDARY_ACTION,
        @SerializedName("moreMenu") MORE_MENU,
    }
}


