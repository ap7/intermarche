package com.intermarche.moninter.domain.mobileLanding

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class MobileLandingItem(
    @SerializedName("type") val type: Type,
    @SerializedName("value") val value: String,
    @SerializedName("media") val media: String? = null,
    @SerializedName("color") val color: String? = null,
    @SerializedName("colorText") val colorText: String? = null,
    @SerializedName("actionType") val actionType: String? = null,
    @SerializedName("actionValue") val actionValue: String? = null,
    @SerializedName("isSticky") val isSticky: Boolean? = null,
    @SerializedName("rank") val rank: Int? = null,
    @SerializedName("prefix") val prefix: String? = null,
    @SerializedName("height") val height: Int? = null,
    @SerializedName("width") val width: Int? = null,
    @SerializedName("subTexts") val subTexts: List<SubText>? = null,
    @SerializedName("styles") val style: MobileLandingItemStyle? = null,
) : Parcelable {
    @Keep
    enum class Type {
        @SerializedName("title")
        TITLE,

        @SerializedName("banner")
        BANNER,

        @SerializedName("headerTitle")
        HEADER_TITLE,

        @SerializedName("header")
        HEADER,

        @SerializedName("paragraph")
        PARAGRAPH,

        @SerializedName("image")
        IMAGE,

        @SerializedName("primaryAction")
        PRIMARY_ACTION,

        @SerializedName("secondaryAction")
        SECONDARY_ACTION,

        @SerializedName("moreMenu")
        MORE_MENU,

        @SerializedName("divider")
        Divider,
    }
}

@Parcelize
@Keep
data class SubText(
    @SerializedName("text") val text: String,
    @SerializedName("styles") val style: MobileLandingItemStyle,
) : Parcelable

@Parcelize
@Keep
data class MobileLandingItemStyle(
    @SerializedName("color") val color: String? = null,
    @SerializedName("weight") val fontWegiht: FontWeight? = FontWeight.REGULAR,
    @SerializedName("alignment") val textAlignment: TextAlignment = TextAlignment.START,
) : Parcelable {
    @Keep
    enum class FontWeight(val htmlTag: String) {
        @SerializedName("bold")
        BOLD("b"),

        @SerializedName("regular")
        REGULAR(""),

        @SerializedName("italic")
        ITALIC("i"),

        @SerializedName("underline")
        UnderLine("u"),
    }

    @Keep
    enum class TextAlignment {
        @SerializedName("start")
        START,

        @SerializedName("center")
        CENTER,

        @SerializedName("end")
        END,
    }
}
