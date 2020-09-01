package com.intermarche.moninter.domain.versionstatus

import com.google.gson.annotations.SerializedName


data class AppVersionStatusConfig(
        @SerializedName("blocked")
        val blocked: Configuration?,
        @SerializedName("deprecated")
        val deprecated: Configuration?,
        @SerializedName("maintenance")
        val maintenance: Configuration?
)

data class Configuration(
        @SerializedName("buttons")
        val buttons: List<Button>,
        @SerializedName("message")
        val message: String,
        @SerializedName("title")
        val title: String
)

data class Button(
        @SerializedName("label")
        val label: String,
        @SerializedName("type")
        val type: VersionStatusButtonType,
        @SerializedName("value")
        val value: String?
)

enum class VersionStatusButtonType {
    @SerializedName("QUIT")
    QUIT,
    @SerializedName("CANCEL")
    CANCEL,
    @SerializedName("LINK")
    LINK
}
