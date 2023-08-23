package com.intermarche.moninter.domain.versionstatus

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class AppVersionStatusConfig(
    @SerializedName("blocked")
    val blocked: Configuration?,
    @SerializedName("deprecated")
    val deprecated: Configuration?,
    @SerializedName("maintenance")
    val maintenance: Configuration?,
)

@Keep
data class Configuration(
    @SerializedName("buttons")
    val buttons: List<Button>,
    @SerializedName("message")
    val message: String,
    @SerializedName("title")
    val title: String,
)

@Keep
data class Button(
    @SerializedName("label")
    val label: String,
    @SerializedName("type")
    val type: VersionStatusButtonType,
    @SerializedName("value")
    val value: String?,
)

@Keep
enum class VersionStatusButtonType {
    @SerializedName("QUIT")
    QUIT,

    @SerializedName("CANCEL")
    CANCEL,

    @SerializedName("LINK")
    LINK,
}
